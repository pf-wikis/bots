package io.github.pfwikis.bots.facts;

import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.temporal.Temporal;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.pfwikis.bots.facts.model.PageTitleList;
import io.github.pfwikis.bots.facts.model.SConcept;
import io.github.pfwikis.bots.facts.model.SFactTypes;
import io.github.pfwikis.bots.facts.model.SProperty;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageTitle;

public class SFactsProperties {
	public static final SProperty<String> Accessory_type = new SProperty<>(
		"Accessory type",
		SFactTypes.STRING)
		.setDescription("The type of accessory.");
	public static final SProperty<String> Affiliate_link = new SProperty<>(
		"Affiliate link",
		SFactTypes.URL)
		.setDescription("An affiliate link that supports the historical society.")
		.setGenerateWikitext("{{#if:{{{Pubcode|}}}|{{Drivethru store|URL|{{#regex-replace:{{uc:{{{Pubcode}}}}}|/[^A-Z0-9]/|}}}}}}");
	public static final SProperty<BigDecimal> Area = new SProperty<>(
			"Area",
			SFactTypes.DECIMAL)
			.setDescription("An area in square miles.");
	public static final SProperty<PageTitleList> Artist = new SProperty<>(
		"Artist",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Artists")
		.setDescription("An artist that worked on this book or product.");
	public static final SProperty<BigDecimal> Aspect_ratio = new SProperty<>(
		"Aspect ratio",
		SFactTypes.DECIMAL)
		.setDescription("An aspect ratio in width/height.");
	public static final SProperty<PageTitleList> Editor = new SProperty<>(
		"Editor",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Real-world people")
		.setDescription("The editor, if this is a collection (e.g. an anthology).");
	public static final SProperty<String> Audio_type = new SProperty<>(
		"Audio type",
		SFactTypes.STRING)
		.setDescription("The type of audio product.");
	public static final SProperty<PageTitleList> Author_all = new SProperty<>(
		"Author all",
		SFactTypes.PAGE_LIST)
		.setGenerateWikitext("{{{Author|}}};{{{Primary author|}}}")
		.setDescription("This entity is automatically filled with all authors, section authors and primary authors.");
	public static final SProperty<PageTitleList> Author = new SProperty<>(
		"Author",
		SFactTypes.PAGE_LIST_ORDERED)
		.setSuggestValuesFrom("Category:Authors")
		.setDescription("This entity was written by the given Person. This property can appear multiple times to indicate multiple authors.");
	public static final SProperty<String> Awards = new SProperty<>(
		"Awards",
		SFactTypes.STRING)
		.setAutocompleteDisabled(true)
		.setDescription("Any awards this product has won.");
	public static final SProperty<String> Bbox = new SProperty<>(
		"Bbox",
		SFactTypes.STRING)
		.setDescription("A bounding box rectangle in geo coordinates.");
	public static final SProperty<String> Blurb_heading = new SProperty<>(
		"Blurb heading",
		SFactTypes.STRING)
		.setAutocompleteDisabled(true)
		.setDescription("A heading for a text.");
	public static final SProperty<String> Blurb_quotee = new SProperty<>(
		"Blurb quotee",
		SFactTypes.STRING)
		.setAutocompleteDisabled(true)
		.setDescription("The source of a quote.");
	public static final SProperty<String> Blurb_text = new SProperty<>(
		"Blurb text",
		SFactTypes.MULTILINE_WIKITEXT)
		.setAutocompleteDisabled(true)
		.setFormNote("This value might be used in multiple locations and should be concise. Consider <code>Blurb text extras</code> for additional content.")
		.setDescription("A text describing the entity in detail.");
	public static final SProperty<String> Blurb_text_extras = new SProperty<>(
		"Blurb text extras",
		SFactTypes.MULTILINE_WIKITEXT)
		.setAutocompleteDisabled(true)
		.setFormNote("This value might be shown after <code>Blurb Text</code>, depending on the way the page uses these fields.")
		.setDescription("More details that can be shown together with <code>Blurb text</code> if there is enough space.");
	public static final SProperty<String> Book_type = new SProperty<>(
		"Book type",
		SFactTypes.STRING)
		.setDescription("The type of book.");
	public static final SProperty<Integer> Chapters = new SProperty<>(
		"Chapters",
		SFactTypes.INTEGER)
		.setDescription("The number of chapters.");
	public static final SProperty<PageTitleList> Composer = new SProperty<>(
		"Composer",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Real-world people")
		.setDescription("The composer who worked on this product.");
	public static final SProperty<PageTitle> Created_from = new SProperty<>(
		"Created from",
		SFactTypes.PAGE)
		.setDescription("Marks a relation between a generated page and its source. This implies, that if the source is deleted this page should be deleted as well.");
	public static final SProperty<String> Debug = new SProperty<>(
		"Debug",
		SFactTypes.STRING)
		.setDescription("This property is meant to be used as a debugging helper and should only store valures temporarily.");
	public static final SProperty<String> Deck_type = new SProperty<>(
		"Deck type",
		SFactTypes.STRING)
		.setDescription("The type of deck in this product.");
	public static final SProperty<String> Board_game_type = new SProperty<>(
		"Board game type",
		SFactTypes.STRING)
		.setDescription("The type of board game of this product.");
	public static final SProperty<String> Number_of_players = new SProperty<>(
		"Number of players",
		SFactTypes.STRING)
		.setDescription("The number of players as a number or range.");
	public static final SProperty<String> Decksize = new SProperty<>(
		"Decksize",
		SFactTypes.STRING)
		.setDescription("The number of cards in this deck.");
	public static final SProperty<String> Description = new SProperty<>(
		"Description",
		SFactTypes.MULTILINE_WIKITEXT)
		.setDescription("A wikitext description of the entity.");
	public static final SProperty<PageTitleList> Designer = new SProperty<>(
		"Designer",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Real-world people")
		.setDescription("The designer working on this product.");
	public static final SProperty<PageTitleList> Developer = new SProperty<>(
		"Developer",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Real-world people")
		.setDescription("The developer who worked on this product.");
	public static final SProperty<String> Dimensions = new SProperty<>(
		"Dimensions",
		SFactTypes.STRING)
		.setDescription("How big the product is.");
	public static final SProperty<Integer> DriveThru_id = new SProperty<>(
		"DriveThru id",
		SFactTypes.INTEGER)
		.setDescription("The DriveThru product id.");
	public static final SProperty<String> Grid = new SProperty<>(
		"Grid",
		SFactTypes.STRING)
		.setDescription("The type of grid used in this product.");
	public static final SProperty<PageTitleList> Director = new SProperty<>(
		"Director",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Real-world people")
		.setDescription("The directory working on this product.");
	public static final SProperty<PageTitleList> Main_book = new SProperty<>(
		"Main book",
		SFactTypes.PAGE_LIST) {
			public List<SProperty<?>> generateProperties(SConcept c, SConcept parent) {
				if(c.containsProperty(Release_date) || c.getSubConcept("Release") != null)
					return Collections.emptyList();
				var date = "{{#if:{{{Main book|}}}|{{#ask:{{#arraymap:"
						+ "{{{Main book|}}}|;|§|[[§]]|\\sOR\\s}}"
						+ "|?Release date#"
						+ "|limit=1"
						+ "|sort=Release date"
						+ "|format=plainlist"
						+ "|searchlabel="
						+ "|mainlabel=-"
						+ "|default="
						+ "|headers=hide"
						+ "}}|}}";
				return List.of(
					Release_date.withGenerateWikitext(date),
					Release_date_sort.withGenerateWikitext(
						date.replace("?Release date#", "?Release date sort#")
							.replace("|default=|headers=hide}}|}}", "|default=9999-01-01|headers=hide}}|9999-01-01}}")
					)
				);
			}
		}
		.setSuggestValuesFrom("Category:Facts about Books")
		.setDescription("The main books that make up this Adventure Path.")
		.setFormNote("List the Facts pages here.");
	public static final SProperty<PageTitle> Member_category = new SProperty<>(
		"Member category",
		SFactTypes.PAGE)
		.setDescription("The category that collects members of this series.")
		.setRequired(true);
	public static final SProperty<String> Discs = new SProperty<>(
		"Discs",
		SFactTypes.STRING)
		.setDescription("The number discs in this audio product.");
	public static final SProperty<String> Engine = new SProperty<>(
		"Engine",
		SFactTypes.STRING)
		.setDescription("The engine used in this video game.");
	public static final SProperty<String> Errata = new SProperty<>(
		"Errata",
		SFactTypes.STRING)
		.setAutocompleteDisabled(true)
		.setDescription("A link to all the erratas related to this book.");
	public static final SProperty<PageTitleList> Fact_type = new SProperty<>(
		"Fact type",
		SFactTypes.PAGE_LIST)
		.setGenerateWikitext("unknown")
		.setRequired(true)
		.setDescription("The type of fact represented by this entity. This should be a reference to the template that created it.");
	public static final SProperty<PageTitleList> Follows = new SProperty<>(
		"Follows",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Namespace:Main")
		.setDescription("The previous release.");
	public static final SProperty<String> Full_title = new SProperty<>(
		"Full title",
		SFactTypes.STRING) {
			public List<SProperty<?>> generateProperties(SConcept c, SConcept parent) {
				return List.of(Is_playtest.withGenerateWikitext(
					"{{#string-contains:{{lc:{{{Full title|{{{Name|}}}}}}}}|playtest|yes|no}}"
				));
			}
		}
		.setAutocompleteDisabled(true)
		.setFormNote("Fill this only, if the commonly used title of this product is a shorter form of the full title.")
		.setDescription("The full book title. This should only be used in addition to name if the book has a long name that is not typically used in its full form.");
	public static final SProperty<Boolean> Is_playtest = new SProperty<>(
		"Is playtest",
		SFactTypes.BOOLEAN)
		.setDescription("If this product is part of a playtest");
	public static final SProperty<PageTitle> Gallery_page = new SProperty<>(
		"Gallery page",
		SFactTypes.PAGE)
		.setGenerateWikitext("{{#if:{{{Gallery|}}}|Category:Artwork from {{{Gallery}}}|Category:Artwork from {{PAGENAME}}}}")
		.setDescription("The category page of the gallery of images belonging to this entity.");
	public static final SProperty<String> Gallery = new SProperty<>(
		"Gallery",
		SFactTypes.STRING) {
			public List<SProperty<?>> generateProperties(SConcept c, SConcept parent) {
				return List.of(Gallery_page);
			};
		}
		.setAutocompleteDisabled(true)
		.setDescription("If the gallery has a different category name than \"Artwork from PAGENAME\".");
	public static final SProperty<String> Genre = new SProperty<>(
		"Genre",
		SFactTypes.STRING)
		.setDescription("The genre of this product.");
	public static final SProperty<Temporal> Golarion_date = new SProperty<>(
		"Golarion date",
		SFactTypes.DATE)
		.setDescription("The AT time this work of fiction is set in.");
	public static final SProperty<Temporal> Golarion_end_date = new SProperty<>(
		"Golarion end date",
		SFactTypes.DATE)
		.setDescription("The AT time this work of fiction is set in.")
		.setFormNote("Only fill this if it is different from the start date.");
	public static final SProperty<String> Id = new SProperty<>(
			"Id",
			SFactTypes.STRING);
	public static final SProperty<PageTitleList> Includes_work = new SProperty<>(
		"Includes work",
		SFactTypes.PAGE_LIST)
		.setDescription("Other works that are included in this collection.");
	public static final SProperty<PageTitle> Image = new SProperty<>(
		"Image",
		SFactTypes.IMAGE)
		.setDescription("The page of an image representing this entity.");
	public static final SProperty<PageTitle> Logo = new SProperty<>(
			"Logo",
			SFactTypes.IMAGE)
			.setDescription("The page of an image representing the logo of this entity.");
	public static final SProperty<String> Isbn = new SProperty<>(
		"Isbn",
		SFactTypes.ISBN) {
			public List<SProperty<?>> generateProperties(SConcept c, SConcept parent) {
				return List.of(Affiliate_link);
			}
		}
		.setDescription("The ISBN.")
		.setFormNote("Not necessary if there is a Paizo store pubcode. You will see an automatic value then.")
		.setAllowsPattern("^(?=(?:\\D*\\d){10}(?:(?:\\D*\\d){3})?$)[\\d-]+$")
		.setDefaultValue("{{#if:{{{Pubcode|}}}|{{Paizo store|isbn|{{{Pubcode}}}}}}}");
	public static final SProperty<Integer> Level_range_end = new SProperty<>(
		"Level range end",
		SFactTypes.INTEGER)
		.setDescription("This adventure should end with the characters at this level '''or''' this society adventure can be played in a range ending with this level.");
	public static final SProperty<Integer> Level_range_start = new SProperty<>(
		"Level range start",
		SFactTypes.INTEGER)
		.setDescription("This adventure is supposed to be started at this level '''or''' this society adventure can be played in a range starting with this level.");
	public static final SProperty<PageTitleList> Location = new SProperty<>(
		"Location",
		SFactTypes.PAGE_LIST)
		.setDescription("This adventures features the location in a meaningful way.");
	public static final SProperty<Boolean> Sanctioned = new SProperty<>(
		"Sanctioned",
		SFactTypes.TRINARY)
		.setDescription("This adventures is sanctioned for Society play.");
	public static final SProperty<String> Map_type = new SProperty<>(
		"Map type",
		SFactTypes.STRING)
		.setDescription("The type of map.");
	public static final SProperty<String> Material = new SProperty<>(
		"Material",
		SFactTypes.STRING)
		.setDescription("The material this product is made out of.");
	public static final SProperty<String> Miniatures_type = new SProperty<>(
		"Miniatures type",
		SFactTypes.STRING)
		.setDescription("The type of miniatures in this product.");
	public static final SProperty<String> Modes = new SProperty<>(
		"Modes",
		SFactTypes.STRING)
		.setDescription("The video game modes.");
	public static final SProperty<String> Name = new SProperty<>(
		"Name",
		SFactTypes.STRING)
		.setAutocompleteDisabled(true)
		.setDescription("The general name of an entity. This is used for many different types.")
		.setRequired(true);
	public static final SProperty<PageTitleList> Narrator = new SProperty<>(
		"Narrator",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Real-world people")
		.setDescription("A narrator that worked on this book or product.");
	public static final SProperty<String> On_page = new SProperty<>(
		"On page",
		SFactTypes.STRING)
		.setDescription("The page this entity can be found on in the respective book. If the entitity is on multiple pages, this should indicate the starting page. Other allowed values are \"Inside Back Cover\", \"Inside Front Cover\", and \"Inside Covers\".")
		.setAllowsPattern("^(\\d+|Inside Back Cover|Inside Front Cover|Inside Covers)$")
		.setAutocompleteDisabled(true);
	public static final SProperty<Integer> Pages = new SProperty<>(
		"Pages",
		SFactTypes.INTEGER)
		.setDescription("The number of pages in this book.");
	public static final SProperty<PageTitleList> Performer = new SProperty<>(
		"Performer",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Actors (real world)")
		.setDescription("The performer who worked on this product.");
	public static final SProperty<String> Platforms = new SProperty<>(
		"Platforms",
		SFactTypes.STRING)
		.setDescription("The platforms that are supported for this product.");
	public static final SProperty<PageTitleList> Precedes = new SProperty<>(
		"Precedes",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Namespace:Main")
		.setDescription("The next release.");
	public static final SProperty<String> Price = new SProperty<>(
		"Price",
		SFactTypes.STRING)
		.setFormNote("Not necessary if there is a Paizo store pubcode. You will see an automatic value then.")
		.setDescription("The price of this release. Should be in the form \"$4.99\".")
		//.setAllowsPattern("^(Free|[$€]\\d+(.\\d+)?)$")
		.setDefaultValue("{{#if:{{{Pubcode|}}}|{{Paizo store|price|{{{Pubcode}}}}}}}");
	public static final SProperty<PageTitleList> Primary_author = new SProperty<>(
		"Primary author",
		SFactTypes.PAGE_LIST_ORDERED) {
			public List<SProperty<?>> generateProperties(SConcept c, SConcept parent) {
				return List.of(Author_all);
			};
		}
		.setSuggestValuesFrom("Category:Authors")
		.setFormNote("Only set this if there are authors on the cover and they are different from <code>Authors</code>")
		.setDescription("This entity was written by the given Person. This property can appear multiple times to indicate multiple authors. Compared to the Author property this should be credited on the cover page.");
	public static final SProperty<PageTitleList> Producer = new SProperty<>(
		"Producer",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Real-world people")
		.setDescription("The producer working on this product.");
	public static final SProperty<PageTitleList> Programmer = new SProperty<>(
		"Programmer",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Real-world people")
		.setDescription("The programmer working on this product.");
	public static final SProperty<String> Pubcode = new SProperty<>(
		"Pubcode",
		SFactTypes.STRING) {
			public List<SProperty<?>> generateProperties(SConcept c, SConcept parent) {
				if(parent != null) {
					parent.getGeneratedProperties().add(Ratings
						.withGenerateWikitext("{{#ask:[[Fact type::"+c.getPrimaryFactType()+"]]"
							+"[[-Has subobject::{{FULLPAGENAME}}]][[Pubcode::+]]"
							+"|?Ratings=|format=plainlist|mainlabel=-|default=|searchlabel="
							+"|sort=Number of ratings|order=desc|limit=1}}"
					));
					
					parent.getGeneratedProperties().add(Has_pubcode
						.withGenerateWikitext("{{#if:{{#ask:[[Fact type::"+c.getPrimaryFactType()+"]]"
								+"[[-Has subobject::{{FULLPAGENAME}}]][[Pubcode::+]]"
								+"|?Pubcode=|format=plainlist|mainlabel=-|default=|searchlabel="
								+"|limit=1}}|yes|no}}")
					);
				}
				else {
					c.getGeneratedProperties().add(Has_pubcode.withGenerateWikitext("{{#if:{{{Pubcode|}}}|yes|no}}"));
				}
				return List.of(Ratings, Number_of_ratings);
			}
		}
		.setAutocompleteDisabled(true)
		.setFormNote("e.g. PZO9500-HC")
		.setDescription("The publisher's product code for this release. Tyically a Paizo pubcode.");
	public static final SProperty<Boolean> Has_pubcode = new SProperty<>(
			"Has pubcode",
			SFactTypes.BOOLEAN)
			.setDescription("If any of the releases of this product have a pubcode");
	public static final SProperty<PageTitleList> Publisher = new SProperty<>(
		"Publisher",
		SFactTypes.PAGE_LIST)
		.setFormNote("Typically Paizo Inc.")
		.setSuggestValuesFrom("Category:Publishers")
		.setDescription("The publisher of this book or product.");
	public static final SProperty<String> Item_quantity = new SProperty<>(
		"Item quantity",
		SFactTypes.STRING)
		.setDescription("The number of elements included in the product.");
	public static final SProperty<BigDecimal> Ratings = new SProperty<>(
		"Ratings",
		SFactTypes.DECIMAL)
		.setDescription("The rating of the product in the paizo store.")
		.setGenerateWikitext("{{#if:{{{Pubcode|}}}|{{Paizo store|ratings|{{{Pubcode}}}}}}}");
	public static final SProperty<BigDecimal> Number_of_ratings = new SProperty<>(
		"Number of ratings",
		SFactTypes.DECIMAL)
		.setDescription("The number of ratings of the product in the paizo store.")
		.setGenerateWikitext("{{#if:{{{Pubcode|}}}|{{Paizo store|number of ratings|{{{Pubcode}}}}}}}");
	public static final SProperty<PageTitleList> Region = new SProperty<>(
		"Region",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Locations")
		.setDescription("The region shown on this map.");
	public static final SProperty<Integer> Year = new SProperty<>(
		"Year",
		SFactTypes.INTEGER)
		.setDescription("A numeric year when something happened.");
	public static final SProperty<Integer> Year_end = new SProperty<>(
			"Year end",
			SFactTypes.INTEGER)
			.setDescription("A numeric year of a year range. Exclusive.");
	public static final SProperty<Integer> Year_start = new SProperty<>(
			"Year start",
			SFactTypes.INTEGER)
			.setDescription("A numeric year of a year range. Inclusive.");
	public static final SProperty<Temporal> Release_date_sort = new SProperty<>(
		"Release date sort",
		SFactTypes.DATE)
		.setGenerateWikitext("{{#coalesce:{{{Release date|}}}|9999-01-01}}")
		.setDefaultValue("9999-01-01")
		.setDescription("Automatically generated property that stores the release date or 9999-01-01 if there is none. Used for sorting");
	public static final SProperty<String> Release_year = new SProperty<>(
		"Release year",
		SFactTypes.STRING)
		.setGenerateWikitext("{{#rmatch:{{{Release date|}}}-{{{Serialized|}}}|.*?([0-9]{4}).*|${1}|unknown}}")
		.setDefaultValue("unknown")
		.setDescription("The year in which this product was released. This is typically automatically calculated.");
	public static final SProperty<Temporal> Release_date = new SProperty<>(
		"Release date",
		SFactTypes.DATE) {
			public List<SProperty<?>> generateProperties(SConcept c, SConcept parent) {
				if(parent != null) {
					var date = "{{#ask:[[-Has subobject::{{FULLPAGENAME}}]][[Release date::+]]|?Release date#ISO-P=|sort=Release date|limit=1|order=ASC|mainlabel=-|searchlabel=|default=}}";
					//if serialized we also want to check that
					if(parent.containsProperty(Serialized)) {
						parent.getGeneratedProperties().addAll(List.of(
								Release_year.withGenerateWikitext(
									date.replace("#ISO-P", "#-F[Y]").replace("|default=}}", "|default={{#rmatch:{{{Serialized|}}}|.*?([0-9]{4}).*|${1}|unknown}}}}")
								),
								Release_date.withGenerateWikitext(date.replace("|default=}}", "|default={{#rmatch:{{{Serialized|}}}|.*?([0-9]{4}).*|${1}|}}}}")),
								Release_date_sort.withGenerateWikitext(
									date.replace("|default=}}", "|default={{#rmatch:{{{Serialized|}}}|.*?([0-9]{4}).*|${1}|9999}}-01-01}}")
								)
							));
					}
					else {
						parent.getGeneratedProperties().addAll(List.of(
								Release_year.withGenerateWikitext(
									date.replace("#ISO-P", "#-F[Y]").replace("|default=}}", "|default=unknown}}")
								),
								Release_date.withGenerateWikitext(date),
								Release_date_sort.withGenerateWikitext(
									date.replace("|default=}}", "|default=9999-01-01}}")
								)
							));
					}
				}
				
				return List.of(
					Release_date_sort,
					Release_year
				);
			};
		}
		.setDescription("The release date or a partial release date.");
	public static final SProperty<String> Release_note = new SProperty<>(
		"Release note",
		SFactTypes.STRING)
		.setDescription("A short note to differentiate this release from a similar one. Currently used for Society versions.");
	public static final SProperty<String> Release_type = new SProperty<>(
		"Release type",
		SFactTypes.STRING)
		.setDescription("What differentiates this release from others. E.g. PDF, Hardover or Special Edition.");
	public static final SProperty<PageTitle> Represented_by_page = new SProperty<>(
		"Represented by page",
		SFactTypes.PAGE)
		.setFormNote("Only fill this if it is different from the Main page of the same name.")
		.setSuggestValuesFrom("Namespace:Main")
		.setDefaultValue("{{#ifexist:{{ROOTPAGENAME}}|{{ROOTPAGENAME}}}}")
		.setDescription("This entity is best represented by this wikipage.");
	public static final SProperty<String> Rule_system = new SProperty<>(
		"Rule system",
		SFactTypes.STRING)
		.setSuggestValuesFrom("Property:Rule system")
		.setDescription("Which RPG system is used in this product.");
	public static final SProperty<String> Runtime = new SProperty<>(
		"Runtime",
		SFactTypes.STRING)
		.setAutocompleteDisabled(true)
		.setDescription("The runtime given as a number and a unit.");
	public static final SProperty<String> Serialized = new SProperty<>(
		"Serialized",
		SFactTypes.STRING)
		.setDescription("If the contents were serialized, note the month and year of both the start and end of serialization.");
	public static final SProperty<PageTitleList> Series = new SProperty<>(
		"Series",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Namespace:Main")
		.setDescription("The series this book belongs to.");
	public static final SProperty<String> Text = new SProperty<>(
		"Text",
		SFactTypes.MULTILINE_WIKITEXT)
		.setAutocompleteDisabled(true)
		.setDescription("A text describing the entity in detail.");
	public static final SProperty<Integer> To_page = new SProperty<>(
		"To page",
		SFactTypes.INTEGER)
		.setDescription("Can only be used together with On page to give a full page range for the entity.");
	public static final SProperty<String> Video_game_type = new SProperty<>(
		"Video game type",
		SFactTypes.STRING)
		.setDescription("The type of video game.");
	public static final SProperty<String> Web_enhancement = new SProperty<>(
		"Web enhancement",
		SFactTypes.STRING)
		.setAutocompleteDisabled(true)
		.setDescription("Links to all the web enhancements belonging to this product.");
	public static final SProperty<String> Website = new SProperty<>(
		"Website",
		SFactTypes.URL)
		.setFormNote("Not necessary if there is a Paizo store pubcode. You will see an automatic value then.")
		.setAutocompleteDisabled(true)
		.setDescription("An URL that is strongly linked to this entity. E.g. the Paizo page for a book. "
				+ "Defaults to a Paizo shop URL if the Pubcode matches one in the store.")
		.setDefaultValue("{{#if:{{{Pubcode|}}}|{{Paizo store|URL|{{{Pubcode}}}}}}}")
		;
	public static final SProperty<String> Website_name = new SProperty<>(
		"Website name",
		SFactTypes.STRING)
		.setFormNote("This should be a simple name for the general website, not the specific url.")
		.setDescription("The name of the website referenced.");
	public static final SProperty<PageTitleList> Writer = new SProperty<>(
		"Writer",
		SFactTypes.PAGE_LIST)
		.setSuggestValuesFrom("Category:Real-world people")
		.setDescription("The writer working on this non-book product.");
	public static final SProperty<Boolean> Is_subsection = new SProperty<>(
		"Is subsection",
		SFactTypes.BOOLEAN)
		.setDescription("Marks this section as a subsection of the previous section.")
		.setDefaultValue("No");
	public static final SProperty<Temporal> Event_date = new SProperty<>(
		"Event date",
		SFactTypes.DATE)
		.setDescription("The date an Event occured on.");
	public static final SProperty<Temporal> Event_end_date = new SProperty<>(
		"Event end date",
		SFactTypes.DATE)
		.setDescription("The date an Event ended on if it had a duration.");
	public static final SProperty<String> Event_description = new SProperty<>(
		"Event description",
		SFactTypes.MULTILINE_WIKITEXT)
		.setDescription("The date an Event ended on if it had a duration.");
	public static final SProperty<String> Event_keyword = new SProperty<>(
		"Event keyword",
		SFactTypes.STRING)
		.setDescription("A keyword associated with an event used for selecting certain events.");
	public static final SProperty<String> Event_source = new SProperty<>(
		"Event source",
		SFactTypes.STRING)
		.setDescription("A citation footnote where the specific date used is source from.");
	public static final SProperty<String> Society_code_sort = new SProperty<>(
		"Society code sort",
		SFactTypes.STRING)
		.setDescription("A derived version of the Society code for sorting.")
		.setGenerateWikitext("{{#if:{{{Society code|}}}|{{#rreplace:{{{Society code|}}}|(\\D{{!}}^)(\\d)(\\D{{!}}$)|0$2}}}}");
	public static final SProperty<String> Society_code = new SProperty<>(
		"Society code",
		SFactTypes.STRING) {
			public List<SProperty<?>> generateProperties(SConcept c, SConcept parent) {
				return List.of(Society_code_sort);			
			}
		}
		.setDescription("The ID of an adventure typically within society play. Typically 'season-issue'.")
		.setAllowsPattern("^[0-9]+(-[0-9a-zA-Z ]+)?$");
	public static final SProperty<PageTitleList> Metaplot = new SProperty<>(
		"Metaplot",
		SFactTypes.PAGE_LIST)
		.setDescription("The metaplot this adventure is a part of.");
	public static final SProperty<PageTitleList> Faction = new SProperty<>(
		"Faction",
		SFactTypes.PAGE_LIST)
		.setDescription("A list of the factions represented in this adventure.");
	public static final SProperty<List<String>> Society_tag = new SProperty<>(
		"Society tag",
		SFactTypes.VALUE_LIST)
		.setDescription("The Society tags that apply to this adventure.")
		.setSuggestValuesFrom("Property:Society tag");
	public static final SProperty<PageTitleList> Adventure_contact = new SProperty<>(
		"Adventure contact",
		SFactTypes.PAGE_LIST)
		.setDescription("The contact/quest giver/Venture-captain of this adventure.");
	public static final SProperty<String> Notes = new SProperty<>(
		"Notes",
		SFactTypes.MULTILINE_WIKITEXT)
		.setDescription("Notes that are worth mentioning.");
	
	private static final Map<String, SProperty<?>> ALL_PROPERTIES;
	static {
		ALL_PROPERTIES = new HashMap<>();
		for(var f:SFactsProperties.class.getFields()) {
			if(Modifier.isStatic(f.getModifiers()) && SProperty.class.isAssignableFrom(f.getType())) {
				try {
					var p = (SProperty<?>) f.get(null);
					ALL_PROPERTIES.put(p.getName(), p);
				} catch (IllegalArgumentException | IllegalAccessException e) {
					throw new IllegalStateException("Could not collection property "+f, e);
				}
			}
		}
	}
	
	public static List<SProperty<?>> getAll() {
		return ALL_PROPERTIES.values()
			.stream()
			.sorted(Comparator.comparing(p->p.getName()))
			.toList();
	}
}
