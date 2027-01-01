package io.github.pfwikis.bots.paizoretriever;

import java.io.IOException;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.io.support.ClassicRequestBuilder;

import com.beust.jcommander.Parameters;
import com.google.common.util.concurrent.Uninterruptibles;

import io.github.pfwikis.bots.common.bots.DualBot;
import io.github.pfwikis.bots.common.bots.RunContext;
import io.github.pfwikis.bots.paizoretriever.PZCategoryResponse.PZCategory;
import io.github.pfwikis.bots.paizoretriever.RatingsModel.Bottomline;
import io.github.pfwikis.bots.paizoretriever.State.Props;
import io.github.pfwikis.bots.utils.Hash32;
import io.github.pfwikis.bots.utils.Jackson;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.creativecouple.validation.isbn.ISBN;
import online.hegner.mwapigen.ttrpghistory.action.parameters.EditContentmodel;
import online.hegner.mwapigen.ttrpghistory.common.NS;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;
import tools.jackson.databind.JsonNode;

@Slf4j
@Getter @Setter
@Parameters
public class PaizoRetriever extends DualBot {
	
	private static final Duration SLEEP = Duration.ofMillis(100);
	private static final MWTitle STATE_PAGE = MWTitle.of(NS.TEMPLATE, "Paizo store/data");
	private static final Set<String> WANTED_CATEGORIES = Set.of(
		"Subscriptions",
		"Pathfinder",
		"Starfinder",
		"Virtual Tabletop",
		"Accessories",
		//we do not want all other games so we list some subcategories here
		"Board Games",
		"Card Games",
		"Pathfinder Adventure Card Game"
	);
	
	public PaizoRetriever() {
		super("paizo-retriever", "Paizo Retriever");
	}
	
	@Override
	public String getDescription() {
		return "This bot keeps an up to date list of Paizo SKU->store page.";
	}

	@Override
	public void run(RunContext ctx) throws Exception {
		var originalState = run.getPfWiki().getWikitext(STATE_PAGE);
		var originalJson = run.getPfRun().getJson().readTree(originalState);
		State state = run.getPfRun().getJson().treeToValue(originalJson, State.class);
		var now = Instant.now();

		try {
			
			try(var client = HttpClients.custom().build()) {
				
				
				
				//get token
				var html = client.execute(ClassicRequestBuilder.get()
						.setUri("https://store.paizo.com")
						.build(),
					resp->{
						String content = EntityUtils.toString(resp.getEntity(), StandardCharsets.UTF_8);
						if(resp.getCode()<300)
							return content;
						else
							throw new IOException("Status "+resp.getCode()+", Content:\n"+content);
					});
				var m = Pattern.compile("\"storefront_api\":\\{\"token\":\"([\\w.-]+)\"").matcher(html);
				if(!m.find()) {
					throw new IllegalStateException("Can't get graphQL token");
				}
				var auth = m.group(1);
				
				//make requests to grpahQL
				var baseRequest = ClassicRequestBuilder.post()
					.setUri("https://store.paizo.com/graphql")
					.setCharset(StandardCharsets.UTF_8)
					.setHeader("Content-Type", "application/json")
					.setHeader("Authorization", "Bearer "+auth)
					.build();
				
				var categoryRoot = collectCategories(client, baseRequest, state);
				//get ratings
				var ratings = getRatings(client);
				categoryRoot.streamResolved()
					//only the ones we want
					.filter(c->WANTED_CATEGORIES.contains(c.getName()))
					//but also their children
					.flatMap(c->c.streamResolved())
					.distinct()
					.forEach(c-> {
						log.info("Collecting products from category '{}'", c.getName());
						String page = null;
						do {
							page = collectResponses(client, baseRequest, state, ratings, c, page, now);
						} while(page != null);
					});
				
			}
		
		} catch(Exception e) {
			log.error("Failed paizo crawling", e);
		} finally {
			var newState = run.getPfRun().getJson().valueToTree(state);
			if(!newState.equals(originalJson)) {
				run.getPfWiki().edit(STATE_PAGE, run.getPfRun().getJson().writeValueAsString(newState), "Automatic update from paizo store");
			}
		}
		
		createPages(state);
	}
	
	private static record PageDef(String name, Function<Props, JsonNode> getter) {}
	private static final List<PageDef> pageDefs = List.of(
		new PageDef("URL", p->Jackson.NODES.stringNode("https://store.paizo.com"+p.getUrl())),
		//new PageDef("name", Props::getName),
		new PageDef("ratings", p->(p.getRatings()==null||p.getRatings().getTotalReviews()<10)?null:(
			Jackson.NODES.numberNode(p.getRatings().getAverageScore()
				.setScale(1, RoundingMode.HALF_UP))
		)),
		new PageDef("number of ratings", p->(p.getRatings()==null||p.getRatings().getTotalReviews()<10)?null:(
			Jackson.NODES.numberNode(p.getRatings().getTotalReviews())
		)),
		new PageDef("price", p->Jackson.stringNodeOrNull(StringUtils.trimToNull(p.getPrice()))),
		new PageDef("isbn", p->Jackson.stringNodeOrNull(checkIsbn(p.getUpc())))
	);
	
	private void createPages(State state) {
		var pages = state.getValues().values().stream()
				.map(p->p.getProperties())
				.filter(p->p.getSku()!=null)
				.filter(p->p.getSku().startsWith("PZ") || p.getSku().startsWith("DYN"))
				.sorted(Comparator.comparing(Props::getSku))
				.toList();
		var intro = "<noinclude>{{Bot created|VirenerusBot#Paizo Retriever|This template is automatically created and update from the paizo webstore.}}</noinclude><includeonly>";
		var outro = "</includeonly><noinclude>[[Category:Data templates]]</noinclude>";
		
		
		run.withOwnUser(api -> {
			var sb = new StringBuilder();
			sb.append(intro)
				.append("{{#switch:{{{1}}}");
			for(var def:pageDefs) {
				sb
					.append("\n|")
					.append(def.name)
					.append("={{#show:Facts:Paizo store/{{#hash32:{{{2}}}|1}}#{{{2}}}|?")
					.append(def.name)
					.append("|link=none}}");
			}
			sb
				.append("\n|{{Error|Unknown property {{{1}}}}}}}")
				.append(outro)
				.append("<noinclude>\n")
				.append("{{Documentation|content=\n")
				.append("This template is able to provide data retrieved directly form the paizo store.")
				.append("It also archives this data by accumulating it over time without removing products no longer in the store")
				.append("<wikitext doctable>")
				.append("<wikitext-row>{{ISBN|{{Paizo store|isbn|PZO9205}}}}</wikitext-row>")
				.append("<wikitext-row>{{Paizo store|URL|PZO9205}}</wikitext-row>")
				.append("<wikitext-row>{{Paizo store|price|PZO9205}}</wikitext-row>")
				.append("<wikitext-row>{{Paizo store|URL|not existing}}</wikitext-row>")
				.append("<wikitext-row>{{Paizo store|not existing}}</wikitext-row>")
				.append("</wikitext>")
				.append("}}</noinclude>");
			api.editIfChange(MWTitle.of("Template:Paizo store"), sb.toString(), "Automatic update from store");
		
			
			
			
			var perHash=pages.stream().collect(Collectors.groupingBy(e->Hash32.hash32(e.getSku(), 1)));
				
			for(var e:perHash.entrySet()) {
				var res = run.getPfRun().getJson().createObjectNode();
				e.getValue().stream()
					.sorted(Comparator.comparing(p->p.getSku()))
					.forEach(p->{
						var r = run.getPfRun().getJson().createObjectNode();
						boolean anyVal = false;
						for(var def : pageDefs) {
							var val = def.getter.apply(p);
							if(val != null) {
								anyVal = true;
								r.set(def.name, val);
							}
						}
						if(anyVal)
							res.set(p.getSku(), r);
					});
				var page = MWTitle.of(NS.FACTS, "Paizo store/"+e.getKey());
				api.editJsonIfChange(page, res, "Automatic Update from store", EditContentmodel.JSONDATA);
			}
			api.editIfChange(
				MWTitle.of(NS.FACTS, "Paizo store"),
				"{{Bot created|VirenerusBot#Paizo Retriever}}[[Category:Facts owned by bots]]",
				"Automatic Update from store"
			);
		});
	}

	private static String checkIsbn(String upc) {
		if(upc == null)
			return null;
		upc = upc.trim();
		
		//UPC is sometimes made up from ISBN-13 and EAN-5 pricing extension
		if(upc.length()==18)
			upc = upc.substring(0,13);
		
		try {
			var isbn = ISBN.valueOf(upc);
			return isbn.toString();
		} catch(Exception e) {
			return null;
		}
	}
	
	private PZCategory collectCategories(CloseableHttpClient client, ClassicHttpRequest baseRequest, State state) throws IOException {
		var root = new PZCategory();
		root.setResolvedChildren(collectCategories(client, baseRequest, null, new HashMap<>()));
		
		state.getCategories().clear();
		root.streamResolved()
			.forEach(c->state.getCategories().put(c.getEntityId(), new State.Category(
				c.getEntityId(),
				c.getName(),
				new TreeSet<>(c.getResolvedChildren().stream().map(PZCategory::getEntityId).toList())
			)));
		return root;
	}
	
	private List<PZCategory> collectCategories(CloseableHttpClient client, ClassicHttpRequest baseRequest, String id, Map<Long, PZCategory> mapping) throws IOException {
		log.info("Collecting categories for {}", id);
		var query = """
			{
				site {
			      categoryTree(rootEntityId: %s) {
			        entityId
			        name
			        children {
			          entityId
			          name
			          children {
			            entityId
			          }
			        }
			      }
			    }
			}
			""".formatted(id);
		var resp = graphQLRequest(client, baseRequest, query, PZCategoryResponse.class);
		var root = resp.getData().getSite().getCategoryTree();
		
		for(var r:root) {
			r.forEachRaw(c -> {
				if(c.getName() != null) {
					mapping.putIfAbsent(c.getEntityId(), c);
				}
			});
		}
		
		for(var r:root) {
			r.forEachRaw(c -> {
				if(c.getChildren() == null) return;
				for(var cc:c.getChildren()) {
					var existing = mapping.get(cc.getEntityId());
					if(existing == null) {
						try {
							collectCategories(client, baseRequest, Long.toString(cc.getEntityId()), mapping);
						} catch (IOException e) {
							throw new RuntimeException();
						}
					}
					existing = mapping.get(cc.getEntityId());
					c.getResolvedChildren().add(existing);
				}
			});
		}
		return resp.getData().getSite().getCategoryTree();
	}

	@SneakyThrows
	private String collectResponses(CloseableHttpClient client, ClassicHttpRequest baseRequest, State state, Map<Long, Bottomline> ratings, PZCategory category, String page, Instant now) {
		log.info("Querying paizo category '{}' store page '{}'", category.getName(), page);
		//for the structure see https://gql-playground.bigcommerce.com/
		var query = """
				{
					site {
						category (entityId: %s) {
							products (first: 50%s) {
								pageInfo {
									endCursor
									hasNextPage
								}
								edges {
									node {
										entityId
										name
										sku
										upc
										path
										defaultImage {
											urlOriginal
										}
										categories {
							            	edges {
							              		node {
									                entityId
								              	}
								            }
								        }
										variants {
						                    edges {
						                    	node {
						                    		sku
													upc
													defaultImage {
														urlOriginal
													}
						                    		prices {
														price {
															formattedV2
														}
														retailPrice {
															formattedV2
														}
													}
						                   		}
						                    }
						                }
									}
								}
							}
						}
					}
				}
				""".formatted(
					Long.toString(category.getEntityId()),
					page==null?"":(", after:\""+page+"\"")
				);
			
			var resp = graphQLRequest(client, baseRequest, query, GraphQLResponse.class);
			var products = resp.getData().getSite().getCategory().getProducts();
			
			products.getEdges().forEach(e->state.addEntries(e.getNode(), ratings.get(e.getNode().getEntityId()), now));
			
			if(products.getPageInfo().isHasNextPage()) {
				Uninterruptibles.sleepUninterruptibly(SLEEP);
				return products.getPageInfo().getEndCursor();
			}
			return null;
	}
	
	private Map<Long, Bottomline> getRatings(CloseableHttpClient client) throws IOException {
		int page = 1;
		var res = new HashMap<Long, Bottomline>(10000);
		
		while(true) {
			Uninterruptibles.sleepUninterruptibly(20, TimeUnit.MILLISECONDS);
			var request = ClassicRequestBuilder.get("https://api-cdn.yotpo.com/v3/storefront/stores/ujyp9JyBJ1nHHMH3CsFH0TdTiitkHjL8iyX1Smwj/ratings?perPage=10&page="+page).build();
			page++;
			log.info("Getting ratings page {}", page);
			var json = client.<String>execute(request, resp->{
				String content = EntityUtils.toString(resp.getEntity(), StandardCharsets.UTF_8);
				if(resp.getCode()<300)
					return content;
				else
					throw new IOException("Status "+resp.getCode()+", Content:\n"+content);
			});
			var resp = run.getPfRun().getJson().readValue(json, RatingsModel.class);
			if(resp.getResponse().getBottomlines().isEmpty()) break;
			resp.getResponse().getBottomlines().forEach(b->res.put(Long.parseLong(b.getProductId()), b));
		}
		return res;
	}

	private <T> T graphQLRequest(CloseableHttpClient client, ClassicHttpRequest baseRequest, String query, Class<T> type) throws IOException {
		var request = ClassicRequestBuilder.copy(baseRequest)
				.setEntity(new StringEntity(run.getPfRun().getJson().writeValueAsString(Map.of("query", query)), ContentType.APPLICATION_JSON))
				.build();
		var json = client.<String>execute(request, resp->{
			String content = EntityUtils.toString(resp.getEntity(), StandardCharsets.UTF_8);
			if(resp.getCode()<300)
				return content;
			else
				throw new IOException("Status "+resp.getCode()+", Content:\n"+content);
		});
		return run.getPfRun().getJson().readValue(json, type);
	}
}
