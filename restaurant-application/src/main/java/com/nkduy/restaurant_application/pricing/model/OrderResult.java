package com.nkduy.restaurant_application.pricing.model;

import com.nkduy.restaurant_application.order2.dto.VoucherRejectReason;

import java.math.BigDecimal;
import java.util.List;

public record OrderResult(
        List<LineResult> lines,
        BigDecimal subTotal,
        BigDecimal orderDiscount,
        BigDecimal deliveryFee,
        BigDecimal deliveryDistance,
        BigDecimal deliveryDiscount,
        BigDecimal total,
        VoucherRejectReason orderReject,
        VoucherRejectReason deliveryReject
) {
}
