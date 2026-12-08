package com.nkduy.restaurant_application.pricing.model;

import java.math.BigDecimal;

public record LineResult(
        String lineId,
        BigDecimal lineTotal,
        BigDecimal discountedAmount,
        BigDecimal finalAmount
) {
}
