package com.nkduy.restaurant_application.product.dto.response;

import com.nkduy.restaurant_application.product.entity.ProductImage;
import com.nkduy.restaurant_application.product.entity.ProductOption;
import com.nkduy.restaurant_application.product.entity.ProductSize;
import com.nkduy.restaurant_application.product.entity.Tag;

import java.math.BigDecimal;
import java.util.List;

public record CreateProductResponse(
        String id,
        String name,
        BigDecimal unitPrice,
        List<ProductOptionResponse> options,
        List<ProductSizeResponse> sizes,
        List<TagResponse> tags,
        List<ProductImageResponse> images
) {
}
