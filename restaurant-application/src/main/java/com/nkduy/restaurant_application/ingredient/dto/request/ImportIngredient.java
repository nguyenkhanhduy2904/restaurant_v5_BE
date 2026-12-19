package com.nkduy.restaurant_application.ingredient.dto.request;

import java.math.BigDecimal;

public record ImportIngredient(
        String branchId,
        String ingredientId,
        BigDecimal quantity
) {
}
