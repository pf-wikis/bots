package io.github.pfwikis.bots.rest.endpoints.infobox;

import io.github.pfwikis.bots.common.api.responses.SemanticSubject;
import lombok.Data;
import online.hegner.mwapigen.ttrpghistory.common.NS;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;

@Data
public class RPInfoboxParam {
	private MWTitle factsPage;
	private SemanticSubject.Container semanticSubject;

	public boolean validate() {
		return factsPage != null && factsPage.getNs().equals(NS.FACTS) && semanticSubject != null;
	}
}