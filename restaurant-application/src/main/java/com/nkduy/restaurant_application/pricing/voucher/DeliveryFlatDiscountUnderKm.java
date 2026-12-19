package com.nkduy.restaurant_application.pricing.voucher;

import java.math.BigDecimal;

public record DeliveryFlatDiscountUnderKm(
        Double km,
        BigDecimal discountAmount
) {
}
