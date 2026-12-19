package com.nkduy.restaurant_application.order2.dto;


import java.math.BigDecimal;
import java.util.List;

public record CartItemResponseDto(
        String lineId,
        String thumbnailUrl,
        String productId,
        String productName,
        String sizeName,
        String sizeId,
        List<String> optionItemNames,
        Integer quantity,
        String note,
        BigDecimal unitPrice,
        BigDecimal lineTotal,
        BigDecimal reducedPrice,
        BigDecimal finalPrice,
        boolean valid,
        List<PreviewErrorDto> errors
) {
}
