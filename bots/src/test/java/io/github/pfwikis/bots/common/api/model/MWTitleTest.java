package io.github.pfwikis.bots.common.api.model;

import org.assertj.core.api.SoftAssertions;
import org.assertj.core.api.junit.jupiter.InjectSoftAssertions;
import org.assertj.core.api.junit.jupiter.SoftAssertionsExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import online.hegner.mwapigen.ttrpghistory.common.Interwiki;
import online.hegner.mwapigen.ttrpghistory.common.NS;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageRef;

@ExtendWith(SoftAssertionsExtension.class)
class MWTitleTest {
	
	@InjectSoftAssertions
	private SoftAssertions softly;

	@ParameterizedTest
	@CsvSource(delimiter = ';', textBlock = """
		Simple;;MAIN;Simple;
		Project:Name;;PROJECT;Name;
		Name1:Name2;;MAIN;Name1:Name2;
		pfw:Simple;PFW;MAIN;Simple;
		Facts:Book#hash;;FACTS;Book;hash
		""")
	
	void test(String in, Interwiki expectedInterwiki, NS expectedNS, String expectedName, String expectedHash) {
		var p = MWTitle.of(in);
		softly.assertThat(p.getInterwiki()).isEqualTo(expectedInterwiki);
		softly.assertThat(p.getNs()).isEqualTo(expectedNS);
		softly.assertThat(p.getName()).isEqualTo(expectedName);
		softly.assertThat(p.getHash()).isEqualTo(expectedHash);
		softly.assertThat(p.toString()).isEqualTo(in);
	}

}
