package com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest;

import com.nkduy.restaurant_application.product.entity.ProductIngredient;

import java.math.BigDecimal;
import java.util.List;

public record ProductSizeRequest(
        String name,
        BigDecimal additionalPrice,
        List<ProductIngredientRequest> ingredients
) {
}
