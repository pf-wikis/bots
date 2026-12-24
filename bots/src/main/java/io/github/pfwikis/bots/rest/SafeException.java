package io.github.pfwikis.bots.rest;

import lombok.Getter;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageTitle;

@Getter
public class SafeException extends RuntimeException {

	private final PageTitle factsPage;
	
	public SafeException(PageTitle factsPage, String msg) {
		super(msg);
		this.factsPage = factsPage;
	}
}
