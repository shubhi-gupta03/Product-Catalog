package com.shubhi.productcatalog.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.constraints.Size;


public record CategoryCreateRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 10_000) String description,
        Long parentId) {}
