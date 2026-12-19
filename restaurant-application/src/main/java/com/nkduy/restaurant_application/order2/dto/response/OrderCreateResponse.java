package com.nkduy.restaurant_application.order2.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderCreateResponse(
        String orderId,
        String message,
        Instant createdAt,
        BigDecimal totalPrice,
        BigDecimal discountedAmount,
        BigDecimal deliveryFee,
        BigDecimal deliveryDiscount,
        String vnpayUrl
) {
}
