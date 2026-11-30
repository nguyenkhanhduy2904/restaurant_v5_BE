package com.nkduy.restaurant_application.order2.dto;

import java.util.List;

public record CartItemRequestDto(
        String lineId, // lineId in FE so we can point what wrong
        String productId,
        Integer quantity,
        String note,
        String sizeId,
        List<String> optionItemIds
) {
}
