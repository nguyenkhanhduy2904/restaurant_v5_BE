package com.nkduy.restaurant_application.pricing.model;

import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;

import java.math.BigDecimal;
import java.util.List;

public record OrderInput(
        List<LineInput> lines,
        BigDecimal deliveryFee,
        Double deliveryDistance,

        OrderVoucher orderVoucher,
        OrderVoucher deliveryVoucher
) {
}
