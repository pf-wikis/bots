package io.github.pfwikis.bots.utils;

import com.fizzed.rocker.RockerModel;

import io.github.pfwikis.bots.common.WikiAPI;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWRef;

public class RockerHelper {
	public static void make(WikiAPI wiki, MWRef page, RockerModel template) {
		var txt = makeWikitext(template);
		wiki.editIfChange(page, txt, "Automatic regeneration of template");
	}
	
	public static String makeWikitext(RockerModel template) {
		var txt = template.render().toString();
		var trimmed = txt.strip();
		return trimmed;
	}
}
