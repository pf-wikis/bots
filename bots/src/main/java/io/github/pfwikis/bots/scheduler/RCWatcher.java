package io.github.pfwikis.bots.scheduler;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import io.github.pfwikis.bots.common.Discord;
import io.github.pfwikis.bots.common.Wiki;
import io.github.pfwikis.bots.common.bots.RunContext;
import io.github.pfwikis.bots.pagesyncer.PageSyncer;
import io.github.pfwikis.bots.templatestyles.TemplateStyles;
import io.github.pfwikis.bots.utils.Retry;
import lombok.extern.slf4j.Slf4j;
import online.hegner.mwapigen.ttrpghistory.action.parameters.QueryLogeventsType;
import online.hegner.mwapigen.ttrpghistory.action.responses.LogEvent;
import online.hegner.mwapigen.ttrpghistory.action.responses.RecentChange;
import online.hegner.mwapigen.ttrpghistory.common.NS;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageRef;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageTitle;

@Slf4j
public class RCWatcher extends Schedulable {
	private final Scheduler p;
	private final Discord discord;
	private final Wiki wiki;
	private Instant nextEditTimestamp;
	private Instant nextMoveTimestamp;
	private long lastRcid = -1;
	private long lastLogid = -1;
	private List<RecentChange> edits;
	private List<LogEvent> moves;
	
	public RCWatcher(Scheduler p, Discord discord, Wiki wiki) {
		super(wiki.name()+"-RCWatcher");
		this.p = p;
		this.discord = discord;
		this.wiki = wiki;
	}
	
	@Override
	public void execute() {
		Thread.currentThread().setName(this.toString());
		
		Retry.forDuration(() -> {
				loadChanges();
				
				for(var change:edits) {
					handleChange(change.getTitle(), change.getTimestamp());
					if(change.getTimestamp() != null && (nextEditTimestamp == null || change.getTimestamp().isAfter(nextEditTimestamp))) {
						nextEditTimestamp = change.getTimestamp();
					}
					lastRcid = Math.max(lastRcid, change.getRcid());
				}
				edits = null;
				for(var change:moves) {
					handleChange(change.getParams().getTargetTitle(), change.getTimestamp());
					if(change.getTimestamp() != null && (nextMoveTimestamp == null || change.getTimestamp().isAfter(nextMoveTimestamp))) {
						nextMoveTimestamp = change.getTimestamp();
					}
					lastLogid = Math.max(lastLogid, change.getLogid());
				}
				moves=null;
				return null;
			},
			Duration.ofMinutes(5),
			10
		);
	}

	private static final Duration OVERLAP = Duration.ofSeconds(5);

	private void loadChanges() {
		if(nextEditTimestamp == null) nextEditTimestamp = Instant.now().minus(24, ChronoUnit.HOURS);
		if(nextMoveTimestamp == null) nextMoveTimestamp = Instant.now().minus(24, ChronoUnit.HOURS);

		//query with a small overlap and dedupe by rcid/logid so that changes
		//sharing the same second as the previous cursor are neither skipped nor processed twice
		log.info("Querying edits since {}", nextEditTimestamp);
		edits = wiki.getSharedApi().getRecentChanges(nextEditTimestamp.minus(OVERLAP), null, null);
		log.info("Querying moves since {}", nextMoveTimestamp);
		moves = wiki.getSharedApi().getRecentLogEvents(AAPIQueryLogeventsType.MOVE, nextMoveTimestamp.minus(OVERLAP));
		Collections.reverse(edits);
		Collections.reverse(moves);

		if(lastRcid >= 0)
			edits = edits.stream().filter(e->e.getRcid() > lastRcid).toList();
		if(lastLogid >= 0)
			moves = moves.stream().filter(e->e.getLogid() > lastLogid).toList();
	}
	
	
	private TemplateStyles botTemplateStyles = new TemplateStyles();
	private PageSyncer botPageSyncer = new PageSyncer();
	
	private void handleChange(PageRef changedPage, Instant changeTime) {
		if(!(changedPage instanceof PageTitle t))
			return;
		
		log.info("RC in {}", changedPage);
		var ctx = RunContext.builder().page(changedPage).build();
		if(t.getNs().equals(NS.FACTS)) {
			/*var title = changedPage;
			//special handling since those never contain facts themselves but feed their parent page
			
			title = StringUtils.removeEnd(title, "/Releases");
			title = StringUtils.removeEnd(title, "/Sections");
			var localCtx = RunContext.builder().page(title).build();
			*/
			//once we created infoboxes and cite templates here
		}
		if(t.getNs().equals(NS.STYLE)) {
			p.scheduleOnce(p.scheduleableBot(wiki, discord, botTemplateStyles, ctx), changeTime);
		}
		if(wiki == Wiki.PF) {
			p.scheduleOnce(p.scheduleableBot(discord, botPageSyncer, ctx), changeTime);
		}
	}
	
	@Override
	public String toString() {
		return "RCWatcher[wiki="+wiki.name()+"]";
	}
}
