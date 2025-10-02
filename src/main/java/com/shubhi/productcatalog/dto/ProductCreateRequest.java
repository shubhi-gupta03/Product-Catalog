package com.shubhi.productcatalog.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// dto/ProductCreateRequest.java
public record ProductCreateRequest(
        @NotBlank @Size(max = 64) String sku,
        @NotBlank @Size(max = 160) String name,
        @Size(max = 10_000) String description,
        @NotNull @Positive BigDecimal price,
        @NotBlank @Size(min = 3, max = 3) String currency,
        @NotNull Long categoryId,
        @NotNull @PositiveOrZero Integer stockQuantity
) {}
