package com.shubhi.productcatalog.dto;


public record CategoryResponse(
        Long id, String name, String description, Long parentId
) {}

