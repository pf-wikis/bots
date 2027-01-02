package io.github.pfwikis.bots.rest;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang3.Strings;

import io.github.pfwikis.bots.common.Wiki;
import io.github.pfwikis.bots.scheduler.Scheduler;
import io.github.pfwikis.bots.utils.Jackson;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Singular;
import lombok.extern.slf4j.Slf4j;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitleLike;
import spark.Request;
import spark.Response;
import spark.Route;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Setter
@Getter
@RequiredArgsConstructor
public abstract class RPEndpoint<T> implements Route {

	private static final Duration DISCORD_REPORT_INTERVAL = Duration.ofMinutes(30);
	private static final Map<Class<? extends Route>, Instant> DISCORD_LOCKS = new ConcurrentHashMap<>();
	private final Class<T> parameterType;
	private final String endpoint;
	protected Wiki wiki;
	protected ObjectMapper json;
	protected Scheduler scheduler;
	
	public abstract RPResult handle(RestProviderBot bot, T param) throws Exception;
	
	public String handle(Request request, Response response) throws Exception {
		var bot = new RestProviderBot();
		T param = null;
		try {
			try {
				scheduler.initBot(wiki, scheduler.getDiscord(), bot);
				var bytes = request.bodyAsBytes();
				param = json.readValue(bytes, parameterType);
				log.info("Requesting {} with param {}", endpoint, param);
				var res = handle(bot, param);
				return wiki.getJson().writeValueAsString(res);
			} catch(Exception e) {
				Throwable potentiallySafe = e;
				//see if there is a safe message in the cause stack to return
				while(potentiallySafe!=null) {
					if(potentiallySafe instanceof SafeException se) {
						return wiki.getJson().writeValueAsString(error(
							se.getFactsPage(),
							Strings.CS.removeStart(e.getMessage(), SafeException.class.getName()+": ")
						));
					}
					potentiallySafe = potentiallySafe.getCause();
				}
				throw e;
			}
		} catch(Exception e) {
			response.status(500);
			log.error("Failed to execute {} on {}", endpoint, param, e);
			if(bot.getDiscord() == null || scheduler.isLocalMode()) return null;
			//report at most once per interval per endpoint class
			var now = Instant.now();
			var report = new boolean[] {false};
			DISCORD_LOCKS.compute(this.getClass(), (c, lastReport)-> {
				if(lastReport == null || lastReport.plus(DISCORD_REPORT_INTERVAL).isBefore(now)) {
					report[0] = true;
					return now;
				}
				return lastReport;
			});
			if(report[0]) {
				bot.getDiscord().reportException(bot, e);
			}
			return null;
		}
		
	}
	
	protected RPResult error(MWTitleLike factsPage, String cause, String... extraCategories) {
		var sb = new StringBuilder()
				.append("{{Error|")
				.append(cause)
				.append("}}");
		for(var cat:extraCategories) {
			sb.append("[[").append(Strings.CS.prependIfMissing(cat, "Category")).append("]]");
		}
		return RPResult.builder()
			.block(new RPBlock(RPBlockType.WIKITEXT, sb.toString()))
			.dependsOn(factsPage!=null?List.of(factsPage):List.of())
			.build();
	}
	
	public static enum RPBlockType {
		WIKITEXT,
		HTML;
	}
	public static record RPBlock(RPBlockType type, String value) {}
	
	@Builder
	@Getter @Setter
	public static class RPResult {
		@Builder.Default
		private UUID uuid = UUID.randomUUID();
		@Singular
		private List<RPBlock> blocks;
		@Singular("dependency")
		private List<MWTitleLike> dependsOn;
		private String headItem;
		private Object data;
	}
}
