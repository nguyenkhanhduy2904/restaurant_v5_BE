package com.nkduy.restaurant_application.product.dto.response;

public record ProductImageResponse(
        String id,
        String imageUrl,
        Integer displayOrder
) {
}
