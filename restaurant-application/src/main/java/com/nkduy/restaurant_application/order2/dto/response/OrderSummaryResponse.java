package com.nkduy.restaurant_application.order2.dto.response;

import com.nkduy.restaurant_application.order2.dto.PaymentMethod;
import com.nkduy.restaurant_application.order2.dto.PaymentStatus;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderSummaryResponse(
        String orderId,
        OrderStatus status,
        BigDecimal finalPrice,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        Instant createdAt
) {
    
}
