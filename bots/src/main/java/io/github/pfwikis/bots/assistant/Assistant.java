package io.github.pfwikis.bots.assistant;

import java.io.IOException;
import java.util.Objects;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;

import com.beust.jcommander.Parameters;

import io.github.pfwikis.bots.common.Discord;
import io.github.pfwikis.bots.common.bots.RunContext;
import io.github.pfwikis.bots.common.bots.SimpleBot;
import io.github.pfwikis.bots.utils.Jackson;
import io.github.pfwikis.bots.utils.StringHelper;
import lombok.extern.slf4j.Slf4j;
import online.hegner.mwapigen.ttrpghistory.common.NS;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageRef;

@Slf4j
@Parameters
public class Assistant extends SimpleBot {
	
	private boolean taskDone = false;

	public Assistant() {
		super("assistant", "Assistant");
	}
	
	@Override
	public String getDescription() {
		return """
		This bot is meant to directly interact with humans. It has multiple tasks:
		
		=== Giving tasks to humans ===
		
		This bot might give tasks to its human handlers via Discord.
		
		=== Reacting to tasks ===
				
		This bot executes the tasks given to it via the [https://github.com/pf-wikis/bots/issues/new/choose tasks page].
		It is meant to start automized tasks with manually given parameters.
		The tasks it understands are:
		
		==== replaceImage ====
		This task is used to replace images with better version, that have a different extension.
		This job uploads a new image with the same name as the given old image, but a new extension. It copies the description
		from the original file. It then replaces every usage of the original file with the new file and then deletes the original
		image.
		""";
	}

	@Override
	public void run(RunContext ctx) throws Exception {
		//check if task is in environment variable
		String env = System.getenv("ISSUE_TEMPLATE");
		log.info("Got task from issue: {}", env);
		if(!StringUtils.isBlank(env)) {
			var task = Jackson.json(run.getServer().getSite()).readValue(env, Task.class);
			if(run.getServer().getSite().getProjectNamespace().equalsIgnoreCase(task.getWiki())) {
				execute(task);
				taskDone = true;
			}
		}
	}
	
	@Override
	public void afterRuns() throws Exception {
		if(!taskDone) {
			reportException("Failed to run a task after being called.");
		}
	}

	private void execute(Task task) throws IOException {
		if(task.getTask() == TaskType.replaceImage) {
			Objects.requireNonNull(task.getImage());
			Objects.requireNonNull(task.getReplaceWith());
			String oldExt = FilenameUtils.getExtension(task.getImage());
			String newExt = FilenameUtils.getExtension(task.getReplaceWith());
			var oldFile = MWTitle.of(task.getImage()).withNS(NS.FILE);
			if(oldExt.equals(newExt) || !run.getWiki().exists(oldFile)) {
				throw new IllegalStateException("Invalid inputs");
			}
			
			
			var description = run.getWiki().getWikitext(oldFile);
			var name = MWTitle.of(NS.FILE, oldFile.getName().substring(0, oldFile.getName().lastIndexOf('.'))+"."+newExt);
			
			if(!run.getWiki().exists(name)) {
				run.getWiki().upload(
					task.getReplaceWith(),
					name,
					description,
					"Higher resolution version of "+task.getImage()
				);
			}
			
			for(PageRef p:run.getWiki().getImageUsage(oldFile)) {
				var oldTxt = run.getWiki().getWikitext(p);
				var nameMatcher = StringHelper.titleToPattern(oldFile.getName(), false);
				var txt = oldTxt.replaceAll(nameMatcher, Strings.CS.removeStart(name.getName(), "File:"));
				if(!oldTxt.equals(txt)) {
					run.getWiki().edit(p, txt, "Replace image with new version");
				}
			}
			run.getWiki().delete(oldFile, "Replaced with [[:"+name+"]]");
			discord.report(
				this,
				"I replaced "
				+ Discord.wikiLink(run.getServer(), oldFile.toString(), "/wiki/"+oldFile)
				+ " with "
				+ Discord.wikiLink(run.getServer(), name.toString(), "/wiki/"+name)
			);
		}
		else {
			throw new IllegalStateException("Unknown task");
		}
	}
}
