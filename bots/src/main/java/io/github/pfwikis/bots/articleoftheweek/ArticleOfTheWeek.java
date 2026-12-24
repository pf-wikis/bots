package io.github.pfwikis.bots.articleoftheweek;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import com.beust.jcommander.Parameters;
import com.beust.jcommander.internal.Lists;

import io.github.pfwikis.bots.common.Discord;
import io.github.pfwikis.bots.common.api.responses.SemanticAsk.Result;
import io.github.pfwikis.bots.common.bots.Run.SingleRun;
import io.github.pfwikis.bots.common.bots.RunContext;
import io.github.pfwikis.bots.common.bots.SimpleBot;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import online.hegner.mwapigen.ttrpghistory.action.parameters.QueryRecentchangesShow;
import online.hegner.mwapigen.ttrpghistory.action.responses.ParseResponse;
import online.hegner.mwapigen.ttrpghistory.action.responses.RecentChange;
import online.hegner.mwapigen.ttrpghistory.common.Exceptions.MissingPageException;
import online.hegner.mwapigen.ttrpghistory.common.NS;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageRefFull;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageTitle;

@Slf4j
@Parameters
public class ArticleOfTheWeek extends SimpleBot {
	
	private static final MWTitle WIDGET_ARTICLE_OF_THE_WEEK = MWTitle.of(NS.WIDGET, "Article of the Week");
	private static final MWTitle TEMPLATE_ARTICLE_OF_THE_WEEK = MWTitle.of(NS.TEMPLATE, "Article of the Week");

	public ArticleOfTheWeek() {
		super("article-of-the-week", "Article of the Week");
	}

	@Override
	public void run(RunContext ctx) throws IOException {
		
		
		var article = findArticle();
		if(article == null) return;
		
		log.info("Chose article {}", article.page);
		
		String pageContent = 
			"""
			<noinclude>
			{{Bot created|VirenerusBot#%s}}
			{{#widget:Article of the Week}}
			</noinclude><includeonly>%s</includeonly>
			""".formatted(this.getBotName(), cutText(article.html));
		
		run.getWiki().editIfChange(WIDGET_ARTICLE_OF_THE_WEEK, pageContent, "Automatic article of the week pick.");
		
		pageContent = 
			"""
			<noinclude>{{Bot created|VirenerusBot#%s}}</noinclude>
			{{Content box
			|title=This week's featured article: [[%s]]
			|content=%s}}
			""".formatted(this.getBotName(), article.getPage(), render(article));
		
		run.getWiki().editIfChange(TEMPLATE_ARTICLE_OF_THE_WEEK, pageContent, "Automatic article of the week pick.");
		
		addBadge(article);
	}

	private static Pattern FEATURED_PATTERN = Pattern.compile("\\| *featured *[\\}\\|]");
	private void addBadge(Candidate article) throws MissingPageException {
		var wikitext = run.getWiki().getWikitext(article.getPage());
		
		if(!FEATURED_PATTERN.matcher(wikitext.toLowerCase()).find()) {
			log.info("Did not find badge");
			var newText = wikitext.replaceAll("(\\{\\{\\s*Badges\\s*\\|)", "$1featured|");
			if(newText.equals(wikitext)) {
				newText = "{{Badges|featured}}"+newText;
			}
			run.getWiki().editIfChange(article.getPage(), newText, "Add featured badge.");
		}
	}

	private String render(Candidate article) {
		return
		"""
		<div class="article-of-the-week">
			<div class="article-of-the-week-content">
				[[File:%s|frameless|upright=0.75|left|link=%s]]
				<div class="article-of-the-week-text">{{#widget:Article of the Week}}</div>
				<div class="article-of-the-week-more">[[%s|read more]]</div>
			</div>
			<div class="article-of-the-week-thanks">'''Thanks to:''' %s</div>
		</div>
		""".formatted(
			article.parsed.getProperties().get("page_image_free"),
			article.page,
			article.page,
			article.changes.stream()
				.map(c->"[[User:"+c.getUser()+"|]]")
				.distinct()
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.collect(Collectors.joining(", "))
		);
	}

	private String cutText(Document html) {
		var raw = html.body().html();
		
		//cut off sections
		raw = raw.replaceAll("(?s)<h\\d.*", "");
		html = Jsoup.parseBodyFragment(raw);
		return html.body().html();
	}
	
	@Data
	public static class Printouts {
	}

	private Candidate findArticle() {
		Duration timeRange = Duration.ofDays(7);
		var options = run.getWiki().getRecentChanges(Instant.now().minus(timeRange), NS.MAIN, QueryRecentchangesShow.builder().NOT_MINOR().NOT_BOT().build());
		var candidates = Lists.newArrayList(options.stream()
			.collect(Collectors.groupingBy(c->c.getPage()))
			.entrySet()
			.stream()
			.map(e-> new Candidate(e.getKey().toFull(run.getWiki()), e.getValue()))
			.toList());
		
		var shouldNotFeatureArticles = run.getWiki().semanticAsk(Printouts.class, "[[Category:Should not be featured]][[:+]]").stream().map(Result::getPage).collect(Collectors.toSet());
		
		candidates.removeIf(c->!c.loadHTML(run));
		candidates.removeIf(c->!isValidPick(c, shouldNotFeatureArticles));
		candidates.forEach(c->c.calculateChangeSize(run));
		candidates.sort(Comparator.comparing(Candidate::getChangeSize).reversed());
		candidates.removeIf(c->c.getChangeSize()==0);
		
		var beforeRed = new ArrayList<>(candidates);
		candidates.removeIf(c->hasTooManyRedLinks(c));
		
		if(beforeRed.isEmpty()) {
			discord.report(this, "There was no candidate matching my requirements.");
			return null;
		}
		if(candidates.isEmpty()) {
			discord.report(this, "I have to ignoring the red link criterium to find candidates.");
			candidates = beforeRed;
		}
		var sb = new StringBuilder()
			.append("Chose ")
			.append(Discord.wikiLink(run.getServer(), candidates.get(0).getPage().getTitle().toString(), "/wiki/"+candidates.get(0).getPage().getTitle().toString()))
			.append("\nCandidates were:\n");
		candidates.forEach(c-> {
			sb
				.append("* ")
				.append(Discord.wikiLink(run.getServer(), c.getPage().getTitle().toString(), "/wiki/"+c.getPage().getTitle().toString()))
				.append(" with an effective change size of "+c.getChangeSize()+"\n");
		});
		discord.report(this, sb.toString());
		return candidates.get(0);
	}
	
	private boolean isValidPick(Candidate cand, Set<PageTitle> shouldNotFeatureArticles) {
		//requires image
		if(StringUtils.isBlank(cand.parsed.getProperties().get("page_image_free"))) {
			log.info("Excluded {}\tbecause it has no image", cand.page);
			return false;
		}
		
		//not real world
		if(cand.parsed.getCategories().stream().anyMatch(c->"Real-world_articles".equals(c.getCategory().getName()))) {
			log.info("Excluded {}\tbecause it is a real-world article", cand.page);
			return false;
		}
		
		//not on ignore list
		if(shouldNotFeatureArticles.contains(cand.page)) {
			log.info("Excluded {}\tbecause it 'Should not be featured'", cand.page);
			return false;
		}
		
		//minimum length
		if(cand.html.text().length() < 600) {
			log.info("Excluded {}\tbecause it is too short", cand.page);
			return false;
		}
		
		return true;
	}
	
	private boolean hasTooManyRedLinks(Candidate cand) {
		//no red links
		int links = cand.parsed.getLinks().size();
		long nonRedLinks = cand.parsed.getLinks().stream().filter(l->Boolean.TRUE.equals(l.getExists())).count();
		if(((double)nonRedLinks)/links < .95) {
			log.info("Excluded {}\tbecause it has too many red links", cand.page);
			return true;
		}
		return false;
	}

	
	private static String[] REMOVED_SELECTORS = {
		"table",
		"div",
		"script",
		"input",
		"style",
		"ul.gallery",
		".mw-editsection",
		"sup.reference",
		".reference-group",
		"ol.references",
		".error",
		".nomobile",
		".noprint",
		".noexcerpt",
		".sortkey",
		"dl",
		"figure",
		".banner"
	};
	private static Document cleanHTML(String html) {
		var doc = Jsoup.parseBodyFragment(html);
		var output = doc.select(".mw-parser-output").first();
		doc.body().children().remove();
		output.children().forEach(doc.body()::appendChild);
		
		for(var select:REMOVED_SELECTORS) {
			doc.select(select).remove();
		}
		return doc;
	}

	@Data
	@RequiredArgsConstructor
	private static class Candidate {
		private final PageRefFull page;
		private final List<RecentChange> changes;
		private long changeSize;
		private ParseResponse parsed;
		private ParseResponse beforeEditsParsed;
		private Document html;
		private Document beforeEditsHtml;
		
		public void calculateChangeSize(SingleRun run) {
			log.info("Loading past text for {}", page);
			
			var oldestChange = changes.stream().min(Comparator.comparing(RecentChange::getOldRevid)).get();
			
			
			//page was moved
			if(oldestChange.getNewlen()-oldestChange.getOldlen() == 0) {
				changeSize = 0;
				return;
			}
			
			//new page
			if(oldestChange.getOldRevid() == 0) {
				changeSize = html.text().length();
			}
			else {
				beforeEditsParsed = run.getWiki().getHTML(oldestChange.getOldRevid());
				beforeEditsHtml=cleanHTML(beforeEditsParsed.getText());
				changeSize = Math.max(0, html.text().length()-beforeEditsHtml.text().length());
			}
		}

		public boolean loadHTML(SingleRun run) {
			log.info("Loading text for {}", page);
			parsed = run.getWiki().getHTML(page);
			if(parsed != null) {
				html=cleanHTML(parsed.getText());
				return true;
			}
			//this happens if the article has been deleted
			return false;
		}
	}

	@Override
	public String getDescription() {
		return
			"""
			This bot is looking through the changes of the last week and
			updates [[Template:Article of the Week]] (and its helper [[Widget:Article of the Week]]) according to these criteria.
			* the article has to have a PageImage
			* the article needs to have a minimum length
			* the article needs to be in the MAIN namespace
			* the article must not be in [[:Category:Real-world articles]]
			* the article must not be in [[:Category:Should not be featured]]
			* from the remaining articles pick the one with the most additions
			* the article contains less than 5% red links
			If no article is found this way, a second round is launched. In this round the red links criterium is ignored. If
			there is still no match, the current article is kept.
			""";
	}

}
