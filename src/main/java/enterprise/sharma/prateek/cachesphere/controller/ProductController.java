package enterprise.sharma.prateek.cachesphere.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import enterprise.sharma.prateek.cachesphere.dto.ApiResponse;
import enterprise.sharma.prateek.cachesphere.dto.ProductResponse;
import enterprise.sharma.prateek.cachesphere.service.ProductCacheService;
import enterprise.sharma.prateek.cachesphere.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

	private final ProductService productService;

	private final ProductCacheService productCacheService;

	/**
	 * Retrieves product directly from MySQL. Both caching layers are bypassed.
	 */
	@GetMapping("/{id}/uncached")
	public ApiResponse<ProductResponse> getProductUncached(@PathVariable Long id) {

		log.info("getProductUncached request received with the id : " + id);

		long startTime = System.nanoTime();

		ProductResponse product = productService.getProductFromDatabase(id);

		double executionTimeMs = (System.nanoTime() - startTime) / 1_000_000.0;

		ApiResponse<ProductResponse> apiResponse = new ApiResponse<>(true, "MYSQL_UNCACHED", executionTimeMs,
				"Product retrieved directly from MySQL", product);

		log.info("Response : " + apiResponse);

		return apiResponse;
	}

	/**
	 * Retrieves product using L1 -> L2 -> MySQL.
	 */
	@GetMapping("/{id}/cached")
	public ApiResponse<ProductResponse> getProductCached(@PathVariable Long id) {

		log.info("getProductUncached request received with the id : " + id);

		long startTime = System.nanoTime();

		ProductCacheService.CacheResult result = productCacheService.getProduct(id);

		double executionTimeMs = (System.nanoTime() - startTime) / 1_000_000.0;

		ApiResponse<ProductResponse> apiResponse = new ApiResponse<>(true, result.cacheLevel(), executionTimeMs,
				"Product retrieved successfully", result.product());
		
		log.info("Response : " + apiResponse);

		return apiResponse;
	}

}
