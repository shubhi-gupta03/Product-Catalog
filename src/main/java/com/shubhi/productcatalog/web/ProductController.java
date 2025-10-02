package com.shubhi.productcatalog.web;

import com.shubhi.productcatalog.domain.Category;
import com.shubhi.productcatalog.domain.Product;
import com.shubhi.productcatalog.dto.ProductCreateRequest;
import com.shubhi.productcatalog.dto.ProductResponse;
import com.shubhi.productcatalog.repository.CategoryRepository;
import com.shubhi.productcatalog.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductController(ProductRepository products, CategoryRepository categories) {
        this.products = products; this.categories = categories;
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(), p.getSku(), p.getName(), p.getDescription(),
                p.getPrice(), p.getCurrency(),
                p.getCategory().getId(), p.getCategory().getName(),
                p.getStockQuantity(), p.getStatus()
        );
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid ProductCreateRequest req) {
        try {
            if (products.existsBySku(req.sku())) {
                return ResponseEntity.badRequest().body("SKU already exists");
            }
            Category cat = categories.findById(req.categoryId()).orElseThrow();
            Product p = new Product();
            p.setSku(req.sku()); p.setName(req.name()); p.setDescription(req.description());
            p.setPrice(req.price()); p.setCurrency(req.currency());
            p.setCategory(cat); p.setStockQuantity(req.stockQuantity());
            p.setStatus("ACTIVE");
            products.save(p);
            return ResponseEntity.status(HttpStatus.CREATED).body("Product created");
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Category not found");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid product data");
        }
    }

    // ADDED: full update with PUT (replace current values with payload values)
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody @Valid ProductCreateRequest req) {
        try {
            Product p = products.findById(id).orElseThrow();

            // if SKU is changing, check uniqueness
            if (!p.getSku().equals(req.sku()) && products.existsBySku(req.sku())) {
                return ResponseEntity.badRequest().body("SKU already exists");
            }

            Category cat = categories.findById(req.categoryId()).orElseThrow();

            p.setSku(req.sku());
            p.setName(req.name());
            p.setDescription(req.description());
            p.setPrice(req.price());
            p.setCurrency(req.currency());
            p.setCategory(cat);
            p.setStockQuantity(req.stockQuantity());
            // keep current status unless provided elsewhere; here we leave it as-is

            return ResponseEntity.ok(toResponse(products.save(p)));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product or category not found");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid product data");
        }
    }

    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(defaultValue = "ACTIVE") String status,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        try {
            Page<ProductResponse> page = products.findByStatusOrderByNameAsc(status, pageable).map(this::toResponse);
            return ResponseEntity.ok(page);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Could not fetch products");
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam String q,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        try {
            Page<ProductResponse> page = products.findByNameContainingIgnoreCase(q, pageable).map(this::toResponse);
            return ResponseEntity.ok(page);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Search failed");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(products.findById(id).map(this::toResponse).orElseThrow());
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            products.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Delete failed");
        }
    }
}
