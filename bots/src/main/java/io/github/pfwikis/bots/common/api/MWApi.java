package io.github.pfwikis.bots.common.api;

import java.util.List;

import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.message.BasicHeader;

import io.github.pfwikis.bots.common.Wiki;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.experimental.Delegate;
import lombok.extern.slf4j.Slf4j;
import online.hegner.mwapigen.ttrpghistory.MediaWikiClient;
import online.hegner.mwapigen.ttrpghistory.action.ActionExecutor.RequestResult;
import online.hegner.mwapigen.ttrpghistory.action.modules.Edit;
import online.hegner.mwapigen.ttrpghistory.action.modules.Parse;
import online.hegner.mwapigen.ttrpghistory.action.modules.Query;
import online.hegner.mwapigen.ttrpghistory.action.parameters.EditContentmodel;
import online.hegner.mwapigen.ttrpghistory.action.parameters.MainAction.MainActionModule;
import online.hegner.mwapigen.ttrpghistory.action.parameters.ParseProp;
import online.hegner.mwapigen.ttrpghistory.action.parameters.QueryProp.QueryPropModule;
import online.hegner.mwapigen.ttrpghistory.action.responses.EditResponse;
import online.hegner.mwapigen.ttrpghistory.action.responses.Page;
import online.hegner.mwapigen.ttrpghistory.action.responses.ParseResponse;
import online.hegner.mwapigen.ttrpghistory.action.responses.QueryResponse;
import online.hegner.mwapigen.ttrpghistory.common.ApiResponse;
import online.hegner.mwapigen.ttrpghistory.common.Exceptions.MissingPageException;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWRef;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitleLike;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageId;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageIdResolver;
import tools.jackson.databind.JavaType;

@Slf4j
public class MWApi implements PageIdResolver {

	@Getter
	private final String botname;
	@Delegate(types= {PageIdResolver.class})
	private final MediaWikiClient api;

	public MWApi(Wiki wiki, String botname, String password, String secret) {
		this.api = new MediaWikiClient(
				wiki.getSite(),
				password,
				HttpClients.custom()
					.setUserAgent("mediawiki-api-client")
					.setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
						.setMaxConnTotal(20)
						.build())
					.setDefaultHeaders(List.of(
				        new BasicHeader("anti-protection", secret)
				    ))
					.build(),
				true
		);
		this.botname = botname;
	}

	@SneakyThrows
	public String getWikitext(MWRef page) throws MissingPageException {
		var q = Parse.create()
				.prop(ParseProp.WIKITEXT)
				.page(page);
		
		return api.action().run(q, ParseResponse.class).getWikitext();
	}
	
	@SneakyThrows
	public boolean exists(MWRef page) {
		if(page instanceof PageId) return true;
		
		var q = Query.create()
			.titles(page);
		
		var resp = api.action().run(q, QueryResponse.class);
		if(resp.getPages().isEmpty()) return false;
		return !Boolean.TRUE.equals(resp.getPages().getFirst().getMissing());
	}
	
	@SneakyThrows
	public Page getPageProperties(MWRef page, QueryPropModule<?>... props) {
		var q = Query.create()
				.prop(props)
				.titles(page);
		
		var resp = api.action().run(q, QueryResponse.class);
		return resp.getPages().getFirst();
	}

	public EditResponse edit(MWRef page, String content, String reason) {
		return edit(page, content, reason, null);
	}
	
	@SneakyThrows
	public EditResponse edit(MWRef page, String content, String reason, EditContentmodel contentModel) {
		log.info("Editing {}", page);
		var q = Edit.create(page)
				.text(content)
				.bot(true)
				.contentmodel(contentModel)
				.summary(botname+": "+reason);
		return api.action().run(q, EditResponse.class);
	}

	@SneakyThrows
	public <T extends ApiResponse> T run(MainActionModule<T> action) {
		return api.action().run(action);
	}
	
	@SneakyThrows
	public <SPEC extends ApiResponse, RES extends SPEC> RES run(MainActionModule<SPEC> action, Class<RES> type) {
		return api.action().run(action, type);
	}
	
	@SneakyThrows
	public <T> RequestResult<T> complexRun(MainActionModule<?> action, String mappedField, JavaType type) {
		return api.action().complexRun(action, mappedField, type);
	}

	@SneakyThrows
	public String getDisplayTitle(MWTitleLike p) {
		return api.action().getDisplayTitle(p);
	}
}
