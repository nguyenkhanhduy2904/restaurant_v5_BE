package com.nkduy.restaurant_application.order2.dto.response;

import java.util.List;

public record ItemStock(
        boolean enoughIngredient,
        List<String> missingIngredients
) {
}
