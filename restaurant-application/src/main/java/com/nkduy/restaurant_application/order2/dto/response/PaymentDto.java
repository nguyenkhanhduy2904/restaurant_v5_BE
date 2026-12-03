package com.nkduy.restaurant_application.order2.dto.response;

import com.nkduy.restaurant_application.order2.dto.PaymentMethod;
import com.nkduy.restaurant_application.order2.dto.PaymentStatus;

import java.time.Instant;

public record PaymentDto(
        String paymentId,
        PaymentStatus paymentStatus,
        PaymentMethod paymentMethod,
        String transactionRef,
        Instant updatedAt,
        String refundStatus
) {
}
