package enterprise.sharma.prateek.cachesphere.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import enterprise.sharma.prateek.cachesphere.dto.ProductResponse;
import enterprise.sharma.prateek.cachesphere.entity.Product;
import enterprise.sharma.prateek.cachesphere.exception.ProductNotFoundException;
import enterprise.sharma.prateek.cachesphere.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

	private final ProductRepository productRepository;

	@Value("${cachesphere.database.simulated-latency-ms}")
	private long simulatedLatencyMs;

	public ProductResponse getProductFromDatabase(Long id) {

		log.info("Fetching product {} from MySQL", id);

		simulateDatabaseLatency();

		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

		return new ProductResponse(product.getId(), product.getName(), product.getDescription(), product.getPrice(),
				product.getUpdatedAt());
	}

	private void simulateDatabaseLatency() {

		try {
			Thread.sleep(simulatedLatencyMs);
		} catch (InterruptedException exception) {

			Thread.currentThread().interrupt();

			throw new IllegalStateException("Database operation interrupted", exception);
		}
	}

}
