package com.nkduy.restaurant_application.product.dto.response;

import com.nkduy.restaurant_application.ingredient.dto.model.IngredientDto;

public record ProductIngredientResponse(
        String id,
        IngredientDto ingredient,
        Double quantity
) {
}
