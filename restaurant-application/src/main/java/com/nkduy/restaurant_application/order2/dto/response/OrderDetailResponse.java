package com.nkduy.restaurant_application.order2.dto.response;

import com.nkduy.restaurant_application.order2.dto.PaymentMethod;
import com.nkduy.restaurant_application.order2.dto.PaymentStatus;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDetailResponse(
        String orderId,
        String userId,
        String branchId,

        BigDecimal priceBeforeDiscount,
        Integer totalItemCount,
        OrderStatus status,
        String address,
        Double longitude,
        Double latitude,
        Instant createdAt,
        String contactPhone,
        String contactName,
        BigDecimal deliveryFee,
        BigDecimal deliveryDiscount,
        BigDecimal orderDiscount,
        List<String> userOrderVoucherId,
        List<String> deliveryVoucherId,
        BigDecimal finalPrice,
        PaymentDto paymentDto,
        List<Order2ItemDto> items
) {
}
