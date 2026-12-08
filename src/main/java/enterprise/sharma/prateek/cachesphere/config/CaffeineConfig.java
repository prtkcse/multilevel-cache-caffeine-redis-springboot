package enterprise.sharma.prateek.cachesphere.config;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import enterprise.sharma.prateek.cachesphere.dto.ProductResponse;

@Configuration
public class CaffeineConfig {

	@Bean
	public Cache<Long, ProductResponse> productCaffeineCache(
			@Value("${cachesphere.cache.caffeine.maximum-size}") long maximumSize,
			@Value("${cachesphere.cache.caffeine.expire-after-write-minutes}") long expiryMinutes) {

		return Caffeine.newBuilder().maximumSize(maximumSize).expireAfterWrite(expiryMinutes, TimeUnit.MINUTES)
				.recordStats().build();
	}

}
