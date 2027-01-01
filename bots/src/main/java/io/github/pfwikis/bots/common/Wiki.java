package io.github.pfwikis.bots.common;

import java.time.Duration;
import java.util.concurrent.Callable;

import io.github.pfwikis.bots.utils.Jackson;
import io.github.pfwikis.bots.utils.SimpleCache;
import io.github.pfwikis.bots.utils.SimpleCache.CacheId;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import online.hegner.mwapigen.ttrpghistory.Site;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWRef;
import online.hegner.mwapigen.ttrpghistory.common.pageref.MWTitle;
import online.hegner.mwapigen.ttrpghistory.common.pageref.PageId;
import tools.jackson.databind.ObjectMapper;

@Getter
@RequiredArgsConstructor
public enum Wiki {
	PF(
		"Pathfinder",
		"pf",
		Site.PF,
		Jackson.json(Site.PF)
	),
	SF(
		"Starfinder",
		"sf",
		Site.SF,
		Jackson.json(Site.SF)
	);
	
	private final String name;
	private final String code;
	private final Site site;
	private final ObjectMapper json;
	private String masterAccount = "VirenerusBot";
	@Setter
	private WikiAPI sharedApi;
	
	
	private final SimpleCache<Object> cache = new SimpleCache<>(Duration.ofDays(1));
	
	@SuppressWarnings("unchecked")
	public synchronized <T> T cache(CacheId cacheId, String key, Callable<T> calc) {
		return (T)cache.cache(cacheId, key, calc);
	}
	
	@SuppressWarnings("unchecked")
	public synchronized <T> T cache(CacheId cacheId, MWRef key, Callable<T> calc) {
		T result = null;
		if(key instanceof PageId id)
			result = (T) cache.cache(cacheId, Integer.toString(id.getId()), calc);
		if(result == null && key instanceof MWTitle t)
			result = (T) cache.cache(cacheId, t.toFullTitle(), calc);
		if(result != null)
			storeInCache(cacheId, key, result);
		return result;
	}
	
	public synchronized void storeInCache(CacheId cacheId, String key, Object value) {
		cache.store(cacheId, key, value);
	}
	
	public synchronized void storeInCache(CacheId cacheId, MWRef key, Object value) {
		if(key instanceof PageId id)
			cache.store(cacheId, Integer.toString(id.getId()), value);
		if(key instanceof MWTitle t)
			cache.store(cacheId, t.toFullTitle(), value);
	}
}
