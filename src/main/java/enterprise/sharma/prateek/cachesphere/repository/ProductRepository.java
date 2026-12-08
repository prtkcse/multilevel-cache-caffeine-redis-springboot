package enterprise.sharma.prateek.cachesphere.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import enterprise.sharma.prateek.cachesphere.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long>{

}
