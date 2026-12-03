package com.nkduy.restaurant_application.order2.dto.request;

import com.nkduy.restaurant_application.order2.dto.PaymentMethod;
import com.nkduy.restaurant_application.order2.dto.PaymentStatus;

import java.math.BigDecimal;

public record OrderCreateRequest(
        OrderPreviewRequest previewRequest,
//        PaymentStatus paymentStatus,
        PaymentMethod paymentMethod,

        String transactionRef
) {
}
