package io.github.pfwikis.bots.facts.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import com.google.common.collect.Lists;

import io.github.pfwikis.bots.facts.SFactsProperties;
import io.github.pfwikis.bots.facts.model.SPropertyGroup.SPropertyGroupBuilder;
import io.github.pfwikis.bots.utils.Jackson;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.Accessors;
import lombok.experimental.Tolerate;
import online.hegner.mwapigen.ttrpghistory.Site;
import online.hegner.mwapigen.ttrpghistory.common.NS;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.node.ObjectNode;

@Value
public class SConcept {
	
	String name;
	String pluralName;
	MWTitle primaryFactType;
	List<MWTitle> allFactTypes;
	List<SConcept> merges;
	List<SPropertyGroup> propertyGroups;
	List<SConcept> subConcepts;
	List<SInfoboxProperty<?>> infoboxProperties;
	List<SProperty<?>> generatedProperties;
	
	public static Builder builder() {
		return new Builder();
	}
	
	@Accessors(fluent = true, chain = true)
	public static class Builder {
		@Setter
		private String name;
		@Setter
		private String pluralName;
		@Setter
		private List<SConcept> merges = Collections.emptyList();
		@Setter
		private List<SPropertyGroup> propertyGroups = Collections.emptyList();
		private List<SInfoboxProperty<?>> infoboxProperties = Collections.emptyList();
		@Setter @Getter
		private List<SConcept.Builder> subConcepts = Collections.emptyList();
		
		public Builder properties(SPropertyGroup.SPropertyGroupBuilder... propertyGroups) {
			this.propertyGroups=Arrays.stream(propertyGroups).map(SPropertyGroupBuilder::build).toList();
			return this;
		}
		
		@Tolerate
		public Builder subConcepts(SConcept.Builder... subs) {
			this.subConcepts=List.of(subs);
			return this;
		}
		
		public Builder infoboxProperties(Object... properties) {
			this.infoboxProperties= Arrays.stream(properties)
				.map(o->switch(o) {
					case SInfoboxProperty<?> p -> p; 
					case SProperty<?> p -> new SInfoboxProperty<>(p); 
					default -> throw new IllegalArgumentException("Unexpected param type "+o.getClass());
				})
				.toList();
			return this;
		}
		
		public SConcept build() {
			return this.build(null);
		}
		
		private SConcept build(SConcept parent) {
			var gens = new ArrayList<SProperty<?>>();
			var builtSubConcepts = new ArrayList<SConcept>();
			
			MWTitle primFactType = null;
			List<MWTitle> factTypes = new ArrayList<>();
			if(parent != null) {
				primFactType = MWTitle.of(NS.TEMPLATE, parent.getPrimaryFactType().getName()+"/"+name);
				for(var p:parent.getAllFactTypes()) {
					factTypes.add(MWTitle.of(NS.TEMPLATE, p.getName()+"/"+name));
					for(var m:merges) {
						factTypes.add(MWTitle.of(NS.TEMPLATE, p.getName()+"/"+m.getName()));
					}
				}
			}
			else {
				primFactType = MWTitle.of(NS.TEMPLATE, "Facts/"+name);
				factTypes.add(primFactType);
				for(var m:merges) {
					factTypes.add(m.getPrimaryFactType());
				}
			}
			
			var c = new SConcept(
				name,
				pluralName,
				primFactType,
				factTypes,
				merges,
				propertyGroups,
				builtSubConcepts,
				infoboxProperties,
				gens
			);
			
			gens.add(SFactsProperties.Fact_type.withGenerateWikitext(c.getAllFactTypes().stream().map(MWTitle::toString).collect(Collectors.joining(";"))));
			for(var propG:propertyGroups) {
				for(var prop:propG.getProperties())
					gens.addAll(prop.generateProperties(c, parent));
			}
			
			for(var sub:subConcepts) {
				builtSubConcepts.add(sub.build(c));
			}
			
			return c;
		}
	}

	public SConcept getSubConcept(String name) {
		for(var sub:subConcepts) {
			if(sub.getName().equals(name))
				return sub;
		}
		return null;
	}
	
	public Iterable<SProperty<?>> allProperties() {
		return propertyGroups.stream()
			.flatMap(pg->pg.getProperties().stream())
			.toList();
	}

	public boolean containsProperty(SProperty<?> p) {
		return propertyGroups.stream().anyMatch(g->g.getProperties().contains(p))
				|| generatedProperties.contains(p);
	}

	public String generateTemplateData(Site site) throws JacksonException {
		var props = Lists.newArrayList(this.allProperties()).stream()
				//.filter(p->p.getGenerateWikitext() == null)
				.toList();
		var params = new ObjectNode(Jackson.json(site).getNodeFactory());
		props.forEach(p->params.set(p.getName(), new ObjectNode(Jackson.json(site).getNodeFactory())
				.put("required", p.isRequired())
				.put("description", p.getDescription())
				.put("default", p.getDefaultValue())
				.put("type", p.getFactType().toTemplateDataType())
			));
		
		var paramOrder = props.stream().map(p->p.getName()).toList();
		return Jackson.json(site).writeValueAsString(new ObjectNode(Jackson.json(site).getNodeFactory())
			.set("params", params)
			.set("paramOrder", Jackson.json(site).valueToTree(paramOrder))
			.put("format", "block"));
	}

	public SProperty<String> typeProp() {
		for(var p:allProperties()) {
			if(p.getName().endsWith(" type"))
				return (SProperty<String>) p;
		}
		return null;
	}
	
	public boolean hasInfoboxProperties() {
		return infoboxProperties!=null && !infoboxProperties.isEmpty();
	}
}