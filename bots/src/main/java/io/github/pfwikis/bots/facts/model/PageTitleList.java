package io.github.pfwikis.bots.facts.model;

import java.util.Collections;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.experimental.Delegate;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageTitle;

@RequiredArgsConstructor
public class PageTitleList implements List<PageTitle> {
	public static final PageTitleList EMPTY = new PageTitleList(Collections.emptyList());
	
	@Delegate
	private final List<PageTitle> list;
	
	public boolean contains(MWTitle title) {
		for(var pt:list) {
			if(pt.getTitle().equals(title)) {
				return true;
			}
		}
		return false;
	}
}
