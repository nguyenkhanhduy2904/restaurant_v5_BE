package com.nkduy.restaurant_application.order2.dto.response;

import com.nkduy.restaurant_application.ingredient.entity.StockStatus;

import java.math.BigDecimal;
import java.util.List;

public record Order2ItemDto(
        String id,
        String name,
        Integer quantity,
        BigDecimal subTotal,
        BigDecimal discounted,
        BigDecimal unitPrice,
        String productId,
        String note,
        String size,
        BigDecimal additionPrice,
        List<String> optionItemNames,
        String thumbnailUrl,
        ItemStock itemStock,
        // true once this line has a review. Filled only for the customer's order detail.
        boolean reviewed


) {
}
