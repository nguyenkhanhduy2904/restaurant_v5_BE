package com.nkduy.restaurant_application.ingredient.dto.response;

import com.nkduy.restaurant_application.ingredient.dto.model.IngredientDto;
import com.nkduy.restaurant_application.ingredient.entity.StockStatus;

import java.math.BigDecimal;

public record BranchIngredientDto(
        IngredientDto ingredient,
        BigDecimal quantity,
        StockStatus status
) {
}
