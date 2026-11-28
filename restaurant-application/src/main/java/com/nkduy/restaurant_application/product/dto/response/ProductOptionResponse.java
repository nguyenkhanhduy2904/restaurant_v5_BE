package com.nkduy.restaurant_application.product.dto.response;

import jdk.dynalink.linker.LinkerServices;

import java.util.List;

public record ProductOptionResponse(
        String id,
        String name,
        Boolean isRequired,
        List<ProductOptionItemResponse> items
) {
}
