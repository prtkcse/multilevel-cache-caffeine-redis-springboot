package enterprise.sharma.prateek.cachesphere.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.benmanes.caffeine.cache.Cache;

import enterprise.sharma.prateek.cachesphere.dto.ProductResponse;
import enterprise.sharma.prateek.cachesphere.service.ProductCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/cache")
@RequiredArgsConstructor
@Slf4j
public class CacheController {

	private final ProductCacheService productCacheService;

	private final Cache<Long, ProductResponse> productCaffeineCache;

	/**
	 * Evicts a particular product from L1 only.
	 */
	@DeleteMapping("/l1/{id}")
	public Map<String, String> evictL1(@PathVariable Long id) {

		productCacheService.evictL1(id);

		return Map.of("message", "Product " + id + " evicted from L1 Caffeine cache");
	}

	/**
	 * Evicts a particular product from both cache layers.
	 */
	@DeleteMapping("/{id}")
	public Map<String, String> evictAll(@PathVariable Long id) {

		productCacheService.evictAll(id);

		return Map.of("message", "Product " + id + " evicted from L1 and L2");
	}

	/**
	 * Clears all L1 entries.
	 */
	@DeleteMapping("/l1")
	public Map<String, String> clearL1() {

		productCacheService.clearL1();

		return Map.of("message", "L1 Caffeine cache cleared successfully");
	}

	/**
	 * Clears all CacheSphere entries from both layers.
	 */
	@DeleteMapping
	public Map<String, String> clearAll() {

		productCacheService.clearAll();

		return Map.of("message", "L1 and L2 caches cleared successfully");
	}

	/**
	 * Returns Caffeine statistics.
	 */
	@GetMapping("/stats")
	public Map<String, Object> getCacheStats() {

		var stats = productCaffeineCache.stats();

		return Map.of("estimatedSize", productCaffeineCache.estimatedSize(),

				"hitCount", stats.hitCount(),

				"missCount", stats.missCount(),

				"hitRate", stats.hitRate(),

				"evictionCount", stats.evictionCount(),

				"requestCount", stats.requestCount());
	}

}
