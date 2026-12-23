package com.nkduy.restaurant_application.product.dto.request;

import com.nkduy.restaurant_application.product.entity.ProductStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.List;

public record ProductMetaData(
        @NotBlank String name,
        String description,
        @NotNull @PositiveOrZero BigDecimal unitPrice,
        @NotNull List<@NotBlank String> tagIds,
        ProductStatus status
) {}
