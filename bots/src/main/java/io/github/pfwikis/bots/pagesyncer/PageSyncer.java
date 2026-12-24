package io.github.pfwikis.bots.pagesyncer;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.ArrayUtils;

import com.beust.jcommander.Parameters;

import io.github.pfwikis.bots.common.bots.DualBot;
import io.github.pfwikis.bots.common.bots.RunContext;
import io.github.pfwikis.bots.common.bots.RunOnPageBot;
import lombok.extern.slf4j.Slf4j;
import online.hegner.mwapigen.ttrpghistory.common.NS;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageRef;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageTitle;

@Slf4j
@Parameters
public class PageSyncer extends DualBot implements RunOnPageBot {

	public PageSyncer() {
		super("page-syncer", "Page Syncer");
	}
	
	@Override
	public String getDescription() {
		return "This bot is regularly copying all pages in the"
				+" [[:Category:Synced to starfinderwiki]] on"
				+" pathfinderwiki.com to starfinderwiki.com.";
	}
	
	private static final NS[] NAMESPACES = {
			NS.MAIN,
			NS.MEDIAWIKI,
			NS.TEMPLATE,
			NS.CATEGORY,
			NS.PROPERTY,
			NS.FORM,
			NS.FACTS,
			NS.WIDGET
	};
	
	private static final MWTitle SYNCED_CAT = MWTitle.of("Category:Synced to starfinderwiki");

	@Override
	public void run(RunContext ctx) throws Exception {
		if(ctx.getPage() != null) {
			runOnPage(ctx.getPage().toTitle(run.getPfRun().getWiki()));
			return;
		}
		var toSyncPages = run.getPfWiki().getPagesInCategory(SYNCED_CAT, NAMESPACES);

        List<MWTitle> titles = toSyncPages.stream()
            .map(p->p.getPage().toTitle().toFullTitle())
            .map(t->t.endsWith("/doc")?t.substring(0,t.length()-4):t)
            .distinct()
            .map(MWTitle::of)
            .toList();
        
        
        Set<String> synced = sync(titles);

        //delete pages from sf that no longer exist in pf
        var pages = run.getSfWiki().getPagesInCategory(SYNCED_CAT);
        for(var page : pages) {
        	if(!synced.contains(page.toTitle().toFullTitle())) {
        		var txt = run.getSfWiki().getWikitext(page);
        		if(!txt.contains("{{Deletion|")) {
        			run.getSfWiki().edit(page, "<noinclude>{{Deletion|This page was originally synced from the pathfinderwiki"
        				+ ", where it no longer exists or is no longer synced. It should be deleted or removed from the category.}}</noinclude>"+txt,
        				"Synced page no longer found in source");
        		}
        	}
        }
    }
	
	private Set<String> sync(List<MWTitle> titles) throws IOException {
		var synced = new HashSet<String>();
        for(var page : titles) {
            sync(page);
            synced.add(page.toFullTitle());

            MWTitle doc = MWTitle.of(page+"/doc");
            if(run.getPfWiki().exists(doc)) {
                sync(doc);
                synced.add(doc.toFullTitle());
            }
            
            MWTitle style = page.withNS(NS.STYLE);
            if(run.getPfWiki().exists(style)) {
                sync(style);
                synced.add(style.toFullTitle());
            }
        }
        return synced;
	}

	public void runOnPage(MWTitle page) throws Exception {
		if(!page.getName().endsWith("/doc"))
			runOnPage(MWTitle.of(page+"/doc"));
		
		if(!ArrayUtils.contains(NAMESPACES, page.getNs())) return;		
		if(run.getPfWiki().getCategories(page).stream().noneMatch(c->c.equals(SYNCED_CAT))) return;
		
		if(page.getName().endsWith("/doc"))
			page = MWTitle.of(page.getName().substring(0, page.getName().length()-4));
        
        sync(List.of(page));
	}

    private void sync(MWTitle page) throws IOException {
    	//make sure that site specific info is stripped
    	page = MWTitle.of(page.toFullTitle());
    	
    	log.info("Syncing {}", page);
        var targetTxt = run.getPfWiki().getWikitext(page);
        if(!page.getNs().equals(NS.STYLE)) {
            targetTxt = "<noinclude>{{Bot created|VirenerusBot#"+botName+"|"
                + "This page is automatically synced from [https://pathfinderwiki.com/wiki/{{FULLPAGENAMEE}} this] pathfinderwiki page. "
                + "Do not edit it here.}}\n\n</noinclude>" //no linebreak after noinclude!!!
                + targetTxt;
        }
        else {
        	targetTxt = "/*This page is automatically synced from https://pathfinderwiki.com/wiki/"
    			+ page
    			+ ". Do not edit it here.*/\n"
                + targetTxt;
        }

    	run.getSfWiki().editIfChange(page, targetTxt, "Autosync from Pathfinderwiki");
    }

}
