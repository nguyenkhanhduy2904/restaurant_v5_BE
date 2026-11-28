package com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest;

import java.math.BigDecimal;

public record ProductIngredientRequest(
        BigDecimal quantity,
        String ingredientId
) {
}
