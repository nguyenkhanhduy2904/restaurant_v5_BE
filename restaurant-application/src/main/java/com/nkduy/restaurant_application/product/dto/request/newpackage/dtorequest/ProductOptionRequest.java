package com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest;

import java.util.List;

public record ProductOptionRequest(
        String name,
        List<ProductOptionItemRequest> optionItems,
        Boolean isRequired
) {
}
