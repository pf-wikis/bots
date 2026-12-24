package io.github.pfwikis.bots.common;

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;

import com.google.common.primitives.Ints;

import io.github.pfwikis.bots.common.bots.Bot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.MarkdownUtil;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;

@Slf4j
@RequiredArgsConstructor
public class Discord implements Closeable {
	
	private static long CHANNEL_BOT_ACTIVITY = 1176658356551811105L;
	private static long CHANNEL_BLOG_WATCH = 1287958801584099380L;
	private static long CHANNEL_ADMINS = 886300705281941514L;
	private static long CHANNEL_MAPPING = 1133657894181671023L;
	private static long CHANNEL_PF = 702358341443256361L;
	private static long CHANNEL_SF = 1094469746545672274L;
	
	private JDA jda;
	private boolean init = false;
	private final String discordToken;
	private long selfId;
	

	public synchronized void init() {
		if(!init) {
			try {
				jda = JDABuilder.createDefault(discordToken).build();
				log.info("To add this bot to a server: {}", jda
					.getInviteUrl(
						Permission.MESSAGE_EXT_EMOJI,
						Permission.MESSAGE_SEND,
						Permission.MESSAGE_MANAGE
				));
				jda.awaitReady();
				selfId = jda.getSelfUser().getIdLong();
				jda.getPresence().setStatus(OnlineStatus.ONLINE);
				init = true;
			} catch(Exception e) {
				log.error("Failed to init discord", e);
			}
		}
	}

	@Override
	public synchronized void close() throws IOException {
		if(init) {
			jda.getPresence().setStatus(OnlineStatus.OFFLINE);
			jda.shutdown();
		}
	}
	
	private StringBuilder messageHeader(Bot<?> bot) {
		return new StringBuilder()
			//append Icon
			.append(bot.getWiki()==Wiki.PF?"<:pf:1176801824620154951> ":"<:sf:1176801894086221824> ")
			//append link to bot
			.append(wikiLink(bot.getWiki(), bot.getBotName(), "/wiki/User:VirenerusBot#"+bot.getBotName()))
			.append(": ");
	}
	
	public static String wikiLink(Wiki wiki, String linkText, String wikiRelativeURL) {
		return MarkdownUtil.maskedLink(linkText, StringUtils.prependIfMissing(wikiRelativeURL.replace(' ', '_'), wiki.getSite().getBaseURL()));
	}

	public void reportException(Bot<?> bot, Exception e) {
		var trace = ExceptionUtils.getStackTrace(e);
		String fullTrace = null;
		//limit because discord only allows 2k characters
		if(trace.length()>1000) {
			fullTrace = trace;
			trace=Optional.ofNullable(e.getMessage()).orElse("No message");
		}
		reportException(bot, trace, fullTrace);
	}
	
	public void reportException(Bot<?> bot, String txt) {
		String fullTrace = null;
		//limit because discord only allows 2k characters
		if(txt.length()>1000) {
			fullTrace = txt;
			txt=txt.substring(0,1000)+"\n…";
		}
		reportException(bot, txt, fullTrace);
	}
	
	private void reportException(Bot<?> bot, String txt, String fullTrace) {
		try {
			var msg = messageHeader(bot)
				.append("**Error**\n")
				//append error
				.append("```java\n")
				.append(txt)
				.append("\n```")
				.toString();
			
			init();
			
			var channel = jda.getTextChannelById(CHANNEL_BOT_ACTIVITY);
			
			var last30 = channel.getIterableHistory()
				.takeAsync(30)
				.get();
			
			var counter = new AtomicInteger(1);
			last30.forEach(old -> {
				if(old.getAuthor().getIdLong()!=jda.getSelfUser().getIdLong()) return;
				if(!old.getContentRaw().startsWith(msg)) return;
				if(!old.getReactions().isEmpty()) return;
				
				counter.addAndGet(Optional.ofNullable(
						Ints.tryParse(old.getContentRaw().replaceAll("(?s)^.*x (\\d+)$", "$1"))
				).orElse(1));
				old.delete().queue();
			});
			
			var msgData = new MessageCreateBuilder()
				.addContent(msg+(counter.get()>1?"\nx "+counter.get():""));
			if(fullTrace != null) {
				msgData.addFiles(FileUpload.fromStreamSupplier("tace.log", ()->new ByteArrayInputStream(fullTrace.getBytes(StandardCharsets.UTF_8))));
			}
			
			jda.getTextChannelById(CHANNEL_BOT_ACTIVITY)
				.sendMessage(msgData.build())
				.setSuppressEmbeds(true)
				.queue();
		} catch(Exception e2) {
			log.error("Failed to report error to discord", e2);
		}
	}
	
	public void report(String msg) {
		init();
		jda.getTextChannelById(CHANNEL_BOT_ACTIVITY)
			.sendMessage(msg)
			.queue();
	}

	public void report(Bot<?> bot, String msg) {
		try {
			init();
			jda.getTextChannelById(CHANNEL_BOT_ACTIVITY)
				.sendMessage(messageHeader(bot).append(msg).toString())
				.setSuppressEmbeds(true)
				.queue();
		} catch(Exception e) {
			reportException(bot, e);
		}
	}
	
	public void reportToBlogWatch(Bot<?> bot, String msg, boolean suppressEmbeds) {
		reportTo(CHANNEL_BLOG_WATCH, bot, messageHeader(bot).append(msg).toString(), suppressEmbeds);
	}
	
	public void reportToMapping(Bot<?> bot, String msg, boolean suppressEmbeds) {
		reportTo(CHANNEL_MAPPING, bot, messageHeader(bot).append(msg).toString(), suppressEmbeds);
	}
	
	public void reportToAdmins(Bot<?> bot, String msg, boolean suppressEmbeds) {
		reportTo(CHANNEL_ADMINS, bot, messageHeader(bot).append(msg).toString(), suppressEmbeds);
	}
	
	public void reportToTalkChannel(Wiki wiki, Bot<?> bot, String msg, boolean suppressEmbeds) {
		reportTo(wiki==Wiki.PF?CHANNEL_PF:CHANNEL_SF, bot, messageHeader(bot).append(msg).toString(), suppressEmbeds);
	}
	
	private void reportTo(long channelId, Bot<?> bot, String msg, boolean suppressEmbeds) {
		init();
		try {
			var channel = jda.getTextChannelById(channelId);
			var history = channel.getHistory()
				.retrievePast(10)
				.submit()
				.join()
				.stream()
				.filter(m->m.getAuthor().getIdLong()==selfId)
				.map(m->m.getContentRaw())
				.collect(Collectors.joining());
			if(history.replaceAll("\\s+", "").contains(msg.replaceAll("\\s+", ""))) {
				log.info("There was already a recent report in discord. Thus I skip:\n{}", msg);
				return;
			}
			doReport(channel, bot, msg, suppressEmbeds);
		} catch(Exception e) {
			reportException(bot, e);
		}
	}
	
	private void doReport(TextChannel channel, Bot<?> bot, String msg, boolean suppressEmbeds) {
		if(msg.length() > 1500) {
			var parts = msg.split("\n+");
			if(parts.length == 1) {
				for(int i=0;i<msg.length();i+=1400) {
					doReport(channel, bot, msg.substring(i, Math.min(msg.length(), i+1400)), suppressEmbeds);
				}
				return;
			}
			for(int i=0;i<parts.length;i++) {
				var p = parts[i];
				while(i+1<parts.length && p.length()+parts[i+1].length() < 1400) {
					i++;
					p+="\n"+parts[i];
				}
				doReport(channel, bot, p, suppressEmbeds);
			}
			return;
		}

		try {
			channel
				.sendMessage(new MessageCreateBuilder().setContent(msg).build())
				.setSuppressEmbeds(suppressEmbeds)
				.queue();
		} catch(Exception e) {
			reportException(bot, e);
		}
	}

	public void removeTooManyErrors() {
		init();
		var channel = jda.getTextChannelById(CHANNEL_BOT_ACTIVITY);
		var lastMsg = channel.getLatestMessageId();
		boolean repeat = true;
		while(repeat) {
			repeat = false;
			var lastFew = channel.getHistoryBefore(lastMsg, 100).complete().getRetrievedHistory();
			var toDelete = new ArrayList<Message>();
			for(int i=1;i<lastFew.size()-1;i++) {
				if(
					lastFew.get(i-1).getContentRaw().contains("**Error**")
					&& lastFew.get(i+0).getContentRaw().contains("**Error**")
					&& lastFew.get(i+1).getContentRaw().contains("**Error**")
				)  {
					toDelete.add(lastFew.get(i));
				}
			}
			if(!toDelete.isEmpty()) {
				log.info("Deleting {} messages", toDelete.size());
				channel.purgeMessages(toDelete);
				repeat = true;
			}
		}
	}
}
