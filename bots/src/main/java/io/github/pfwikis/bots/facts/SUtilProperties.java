package io.github.pfwikis.bots.facts;
import java.lang.reflect.Modifier;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.pfwikis.bots.facts.model.SFactTypes;
import io.github.pfwikis.bots.facts.model.SProperty;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageTitle;

public class SUtilProperties {
	public static final SProperty<PageTitle> Ordered_value = new SProperty<>(
			"Ordered value",
			SFactTypes.PAGE)
			.setDescription("The value of an ordered list entry.");
	public static final SProperty<Integer> Order = new SProperty<>(
			"Order",
			SFactTypes.INTEGER)
			.setDescription("The order value of an ordered list entry.");
	public static final SProperty<Boolean> Image_is_biographical_portrait = new SProperty<>(
			"Image is biographical portrait",
			SFactTypes.BOOLEAN)
			.setDescription("yes for images that are bio portraits. Typically set by File.");
	public static final SProperty<Boolean> Image_is_from_paizo_store = new SProperty<>(
			"Image is from paizo store",
			SFactTypes.BOOLEAN)
			.setDescription("yes for images that are from the paizo store. Typically set by Paizo CUP.");
	public static final SProperty<String> Tag = new SProperty<>(
			"Tag",
			SFactTypes.STRING)
			.setDescription("This is used as a universal marker.");
	public static final SProperty<String> Has_infobox_type = new SProperty<>(
			"Has infobox type",
			SFactTypes.KEYWORD)
			.setDescription("The infobox type associated with this page.");
	public static final SProperty<String> Has_location_type = new SProperty<>(
			"Has location type",
			SFactTypes.KEYWORD)
			.setDescription("The type of the location of interest.");
	public static final SProperty<String> Has_meta_type = new SProperty<>(
			"Has meta type",
			SFactTypes.KEYWORD)
			.setDescription("This property should be used to describe what kind of entity is described by the article.");

	private static final Map<String, SProperty<?>> ALL_PROPERTIES;
	static {
		ALL_PROPERTIES = new HashMap<>();
		for(var f:SUtilProperties.class.getFields()) {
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
	
	@SuppressWarnings("unchecked")
	public static <T> SProperty<T> get(String name) {
		return (SProperty<T>) ALL_PROPERTIES.get(name);
	}
	
	public static List<SProperty<?>> getAll() {
		return ALL_PROPERTIES.values()
			.stream()
			.sorted(Comparator.comparing(p->p.getName()))
			.toList();
	}
}
