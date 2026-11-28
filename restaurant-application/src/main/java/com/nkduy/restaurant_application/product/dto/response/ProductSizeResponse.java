package com.nkduy.restaurant_application.product.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ProductSizeResponse(
        String id,
        String name,
        BigDecimal additionPrice,
        List<ProductIngredientResponse> ingredients
        ) {
}
