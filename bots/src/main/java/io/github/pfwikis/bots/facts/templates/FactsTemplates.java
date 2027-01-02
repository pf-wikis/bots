package io.github.pfwikis.bots.facts.templates;

import static io.github.pfwikis.bots.utils.RockerHelper.make;

import java.io.IOException;
import java.util.stream.Collectors;

import com.beust.jcommander.Parameters;

import io.github.pfwikis.bots.common.Wiki;
import io.github.pfwikis.bots.common.bots.RunContext;
import io.github.pfwikis.bots.common.bots.SimpleBot;
import io.github.pfwikis.bots.facts.SFactsProperties;
import io.github.pfwikis.bots.facts.SModel;
import io.github.pfwikis.bots.facts.model.SConcept;
import io.github.pfwikis.bots.facts.model.SProperty;
import io.github.pfwikis.bots.meta.Meta;
import io.github.pfwikis.bots.rest.endpoints.infobox.autocategorization.AutoCategorizer;
import lombok.extern.slf4j.Slf4j;
import online.hegner.mwapigen.ttrpghistory.Site;
import online.hegner.mwapigen.ttrpghistory.common.NS;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;

@Slf4j
@Parameters
public class FactsTemplates extends SimpleBot {

	public FactsTemplates() {
		super("facts-templates", "Facts Master");
	}

	@Override
	public void run(RunContext ctx) throws IOException {
		var concepts = SModel.getConcepts(run.getServer());
		
		handleAutomaticCategorization();
		
		if(run.getServer()==Wiki.PF) {
			make(run.getWiki(), MWTitle.of(NS.TEMPLATE, "Facts/Helper/Create page buttons"), MakeTemplateCreatePageButtons.template(concepts));
		}
		
		handlePropertyDefinitions();
		
		for(var concept:concepts) {
			handleConcept(run.getServer().getSite(), concept);
		}
	}
	
	private void handleAutomaticCategorization() {
		run.getWiki().editIfChange(
				MWTitle.of(NS.PROJECT, "Automatic categorization"),
				"{{Bot created|VirenerusBot#"+botName+"}}"
				+ "{{tl|Infobox}} adds automatic categories based on the facts page. "
				+ "This page explains what categories are added.\n\n"
				+ "Changes on this page do not change how the infobox bot works. "
				+ "The infobox bot needs to change. "
				+ "Use the discussion page here instead.\n\n"
				+ "For reference, the actual code of the autocategorization is ["
				+ Meta.urlTo(AutoCategorizer.class)+" here].\n\n"
				+ AutoCategorizer.generateDocs(run.getWiki(), run.getServer(), run.getWiki().getSeries2Category()),
				"Update auto categorization documentation"
			);
	}

	private void handlePropertyDefinitions() {
		var patterns = "This page contains the regex patterns of the facts system:\n"
			+ SFactsProperties.getAll()
			.stream()
			.filter(p->p.getAllowsPattern() != null)
			.map(p->" "+p.toSafeName()+"|"+p.getAllowsPattern())
			.collect(Collectors.joining("\n"));
		run.getWiki().editIfChange(MWTitle.of("MediaWiki:Smw_allows_pattern"), patterns, "Update facts patterns");
		
		for(var p:SProperty.getAll()) {
			make(run.getWiki(), MWTitle.of(NS.PROPERTY,p.getName()), MakeProperty.template(p));
		}
	}

	private void handleConcept(Site site, SConcept c) {
		try {
			make(run.getWiki(), MWTitle.of("Template:Facts/"+c.getName()), MakeTemplate.template(site, c));
			make(run.getWiki(), MWTitle.of("Template:Facts/"+c.getName()+"/Input"), MakeTemplateInput.template(c));
			make(run.getWiki(), MWTitle.of("Template:Facts/"+c.getName()+"/Ask"), MakeTemplateAsk.template(c.getName(), c));
			make(run.getWiki(), MWTitle.of("Template:Facts/"+c.getName()+"/Show"), MakeTemplateShow.template(c.getName(), c));
			make(run.getWiki(), MWTitle.of("Form:"+c.getName()), MakeForm.template(c.getName(), c.getPluralName(), c, false));
			make(run.getWiki(), MWTitle.of("Category:Facts about "+c.getPluralName()), MakeCategory.template(c.getName(), c.getPluralName(), c));
			
			for(var subForm:c.getSubConcepts()) {
				handleSubForm(site, c, subForm);
			}
		} catch(Exception e) {
			this.reportException(new RuntimeException("Failed to create facts utilities for "+c.getName(), e));
		}
	}
	
	private void handleSubForm(Site site, SConcept parent, SConcept subForm) {
		try {
			var slashName = parent.getName()+"/"+subForm.getName();
			var spaceName = parent.getName()+" "+subForm.getPluralName();
			make(run.getWiki(), MWTitle.of("Template:Facts/"+slashName), MakeSubTemplate.template(site, parent, subForm));
			make(run.getWiki(), MWTitle.of("Template:Facts/"+slashName+"/Ask"), MakeTemplateAsk.template(slashName, subForm));
			make(run.getWiki(), MWTitle.of("Template:Facts/"+slashName+"/Show"), MakeTemplateShow.template(slashName, subForm));
			make(run.getWiki(), MWTitle.of("Form:"+slashName), MakeForm.template(slashName, spaceName, subForm, true));
			make(run.getWiki(), MWTitle.of("Category:Facts about "+spaceName), MakeCategory.template(slashName, spaceName, subForm));
		} catch(Exception e) {
			this.reportException(new RuntimeException("Failed to create facts utilities for "+subForm.getName(), e));
		}
	}

	@Override
	public String getDescription() {
		var sb = new StringBuilder();
		sb.append("This bot is the ruling automaton in charge of the facts system.")
			.append("It creates most pages in the Property namespace:");
		for(var p:SProperty.getAll()) {
			sb.append("\n* [[Property:$p]]".replace("$p", p.getName()));
		}
		sb.append("\nIt creates the following facts related pages:");
		for(var c:SModel.getConcepts(run.getServer())) {
			sb.append("\n")
			.append(
				"""
				* for $cs
				** '''[[:Template:Facts/$c]]:''' to specify facts of the given kind.
				** '''[[:Template:Facts/$c/Input]]:''' a template showing an input to easily create a new entity
				** '''[[:Template:Facts/$c/Ask]]:''' to easily call a template for each entity of the type.
				** '''[[:Template:Facts/$c/Show]]:''' to easily call a template with the properties of a single entity the type.
				** '''[[:Form:$c]]:''' a form to edit entities of this type in an approachable way.
				** '''[[:Category:Facts about $cs]]:''' the category that organizes the facts.
				""".replace("$cs", c.getPluralName()).replace("$c", c.getName())
			);
		}
		return sb.toString();
	}
		
}
