package io.github.pfwikis.bots.rest.endpoints.infobox.autocategorization;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.pfwikis.bots.common.Wiki;
import io.github.pfwikis.bots.common.WikiAPI;
import io.github.pfwikis.bots.common.api.responses.SemanticSubject;
import io.github.pfwikis.bots.facts.model.SConcept;
import io.github.pfwikis.bots.facts.model.SProperty;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import online.hegner.mwapigen.ttrpghistory.common.NS;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;

@Getter
@RequiredArgsConstructor
public class ACContext {
	private final WikiAPI api;
	private final Wiki wiki;
	private final SConcept concept;
	private final SemanticSubject subject;
	private final Map<MWTitle, MWTitle> series2Category;
	private Set<MWTitle> categories = new HashSet<>();

	public void addCategory(MWTitle category) {
		categories.add(category);
	}
	
	public void addCategory(String categoryName) {
		categories.add(MWTitle.of(NS.CATEGORY, categoryName));
	}
	
	public String categoriesWikitext() {
		return categories.stream()
			.sorted()
			.map(c->"[["+c+"]]")
			.collect(Collectors.joining(""));
	}

	public boolean has(SProperty<?> prop) {
		return concept.containsProperty(prop) && 
			(subject == null || subject.has(prop));
	}
	
	public boolean hasUnset(SProperty<?> prop) {
		return concept.containsProperty(prop) && 
			(subject == null || !subject.has(prop));
	}
	
	public boolean has(SConcept concept) {
		return this.concept.equals(concept) || this.concept.getMerges().contains(concept);
	}

	public boolean has(Wiki wiki) {
		return this.wiki==wiki;
	}
}
