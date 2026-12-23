package com.nkduy.restaurant_application.product.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record UpdateProductImageRequest(
        @NotNull Map<Integer, String> uploadIds
) {
}
