package com.shubhi.productcatalog.web;

import com.shubhi.productcatalog.domain.Category;
import com.shubhi.productcatalog.dto.CategoryCreateRequest;
import com.shubhi.productcatalog.dto.CategoryResponse;
import com.shubhi.productcatalog.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryRepository categories;

    public CategoryController(CategoryRepository categories) { this.categories = categories; }

    private CategoryResponse toResponse(Category c) {
        Long parentId = (c.getParent() != null) ? c.getParent().getId() : null;
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription(), parentId);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid CategoryCreateRequest req) {
        try {
            Category c = new Category();
            c.setName(req.name());
            c.setDescription(req.description());
            if (req.parentId() != null) {
                Category parent = categories.findById(req.parentId()).orElseThrow();
                c.setParent(parent);
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(categories.save(c)));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Parent category not found");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid category data");
        }
    }

    // ADDED: full update with PUT (replace current values with payload values)
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody @Valid CategoryCreateRequest req) {
        try {
            Category c = categories.findById(id).orElseThrow();
            c.setName(req.name());
            c.setDescription(req.description());
            if (req.parentId() != null) {
                Category parent = categories.findById(req.parentId()).orElseThrow();
                c.setParent(parent);
            } else {
                c.setParent(null);
            }
            return ResponseEntity.ok(toResponse(categories.save(c)));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Category not found");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid category data");
        }
    }

    @GetMapping
    public ResponseEntity<?> list() {
        try {
            List<CategoryResponse> out = categories.findAll().stream().map(this::toResponse).toList();
            return ResponseEntity.ok(out);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Could not fetch categories");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(categories.findById(id).map(this::toResponse).orElseThrow());
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Category not found");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            categories.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Delete failed");
        }
    }
}
