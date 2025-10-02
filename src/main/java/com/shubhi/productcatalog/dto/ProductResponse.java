// dto/ProductResponse.java
package com.shubhi.productcatalog.dto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id, String sku, String name, String description,
        BigDecimal price, String currency,
        Long categoryId, String categoryName,
        Integer stockQuantity, String status
) {}
