package com.nkduy.restaurant_application.pricing.model;

import java.math.BigDecimal;
import java.util.List;

public record LineResult(
        String lineId,
        String productId,
        List<String> tagIds,
        int quantity,
        BigDecimal unitPrice,

        BigDecimal lineTotal,
        BigDecimal discountedAmount,
        BigDecimal finalAmount
) {
}
