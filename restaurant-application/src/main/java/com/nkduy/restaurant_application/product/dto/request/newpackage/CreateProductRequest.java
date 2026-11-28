package com.nkduy.restaurant_application.product.dto.request.newpackage;

import com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest.ProductOptionRequest;
import com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest.ProductSizeRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record CreateProductRequest(
        Map<Integer, String> uploadIds,
        String name,
        String desc,
        BigDecimal unitPrice,

        Set<String> tagIds,

        List<ProductOptionRequest> options,

        List<ProductSizeRequest> sizes

) {
}
