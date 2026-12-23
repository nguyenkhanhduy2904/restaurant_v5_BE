package com.nkduy.restaurant_application.product.dto.response;

import com.nkduy.restaurant_application.product.entity.ProductStatus;

import java.math.BigDecimal;
import java.util.List;


public record ProductDetailResponse(
        String id,
        String name,
        BigDecimal unitPrice,

        List<ProductOptionResponse> options,
        List<ProductSizeResponse> sizes,
        List<TagResponse> tags,
        List<ProductImageResponse> images,
        String description,
        ProductStatus status

) {
}
