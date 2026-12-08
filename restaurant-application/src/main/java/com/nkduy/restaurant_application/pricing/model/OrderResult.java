package com.nkduy.restaurant_application.pricing.model;

import java.math.BigDecimal;
import java.util.List;

public record OrderResult(
        List<LineResult> lines,
        BigDecimal subTotal,
        BigDecimal orderDiscount,
        BigDecimal deliveryFee,
        BigDecimal deliveryDiscount,
        BigDecimal total
) {
}
