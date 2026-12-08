package enterprise.sharma.prateek.cachesphere.service;

import java.time.Duration;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;

import enterprise.sharma.prateek.cachesphere.dto.ProductResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductCacheService {

	private final Cache<Long, ProductResponse> productCaffeineCache;

	private final StringRedisTemplate redisTemplate;

	private final ObjectMapper objectMapper;

	private final ProductService productService;

	@Value("${cachesphere.cache.redis.ttl-minutes}")
	private long redisTtlMinutes;

	@Value("${cachesphere.cache.redis.key-prefix}")
	private String redisKeyPrefix;

	public record CacheResult(ProductResponse product, String cacheLevel) {
	}

	public CacheResult getProduct(Long id) {

		// ==========================================
		// L1 CACHE LOOKUP - CAFFEINE
		// ==========================================

		ProductResponse caffeineProduct = productCaffeineCache.getIfPresent(id);

		if (caffeineProduct != null) {

			log.info("L1 cache HIT for product {}", id);

			return new CacheResult(caffeineProduct, "L1_CAFFEINE");
		}

		log.info("L1 cache MISS for product {}", id);

		// ==========================================
		// L2 CACHE LOOKUP - REDIS
		// ==========================================

		String redisKey = getRedisKey(id);

		String redisValue = redisTemplate.opsForValue().get(redisKey);

		if (redisValue != null) {

			log.info("L2 cache HIT for product {}", id);

			ProductResponse redisProduct = deserialize(redisValue);

			// Populate L1 after retrieving from L2.
			productCaffeineCache.put(id, redisProduct);

			return new CacheResult(redisProduct, "L2_REDIS");
		}

		log.info("L2 cache MISS for product {}", id);

		// ==========================================
		// DATABASE LOOKUP
		// ==========================================

		ProductResponse databaseProduct = productService.getProductFromDatabase(id);

		// ==========================================
		// POPULATE L2 CACHE - REDIS
		// ==========================================

		String serializedProduct = serialize(databaseProduct);

		redisTemplate.opsForValue().set(redisKey, serializedProduct, Duration.ofMinutes(redisTtlMinutes));

		// ==========================================
		// POPULATE L1 CACHE - CAFFEINE
		// ==========================================

		productCaffeineCache.put(id, databaseProduct);

		log.info("Product {} populated into L1 and L2", id);

		return new CacheResult(databaseProduct, "MYSQL_CACHE_MISS");
	}

	public void evictL1(Long id) {

		productCaffeineCache.invalidate(id);

		log.info("Product {} evicted from L1 cache", id);
	}

	public void evictAll(Long id) {

		productCaffeineCache.invalidate(id);

		redisTemplate.delete(getRedisKey(id));

		log.info("Product {} evicted from L1 and L2", id);
	}

	public void clearL1() {

		productCaffeineCache.invalidateAll();

		log.info("All L1 cache entries cleared");
	}

	public void clearAll() {

		productCaffeineCache.invalidateAll();

		Set<String> keys = redisTemplate.keys(redisKeyPrefix + "*");

		if (keys != null && !keys.isEmpty()) {
			redisTemplate.delete(keys);
		}

		log.info("All CacheSphere entries cleared from L1 and L2");
	}

	public String getRedisKey(Long id) {

		return redisKeyPrefix + id;
	}

	private String serialize(ProductResponse product) {

		try {
			return objectMapper.writeValueAsString(product);
		} catch (JsonProcessingException exception) {

			throw new IllegalStateException("Unable to serialize product for Redis", exception);
		}
	}

	private ProductResponse deserialize(String value) {

		try {
			return objectMapper.readValue(value, ProductResponse.class);
		} catch (JsonProcessingException exception) {

			throw new IllegalStateException("Unable to deserialize product from Redis", exception);
		}
	}

}
