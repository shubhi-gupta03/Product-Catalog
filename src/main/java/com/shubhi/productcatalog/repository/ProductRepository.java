package com.shubhi.productcatalog.repository;

import com.shubhi.productcatalog.domain.Product;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySku(String sku);

    List<Product> findByStatus(String status);

    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    Page<Product> findByNameContainingIgnoreCase(String namePart, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Product> findByStatusOrderByNameAsc(String status, Pageable pageable);
}
