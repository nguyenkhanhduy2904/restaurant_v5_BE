package com.nkduy.restaurant_application.order2.dto;

import com.nkduy.restaurant_application.branch.entity.Branch;
import com.nkduy.restaurant_application.pricing.model.OrderResult;
import com.nkduy.restaurant_application.voucher2.entity.UserOrderVoucher;

import java.math.BigDecimal;
import java.util.List;

public record Quote(
        Branch branch,
        List<CartItemResponseDto> items,      // already priced (applyPricingToItems)
        OrderResult pricing,
        BigDecimal deliveryFee,               // null if it couldn't be calculated
        Double km,
        UserOrderVoucher userOrderVoucher,    // null if none or not usable
        UserOrderVoucher userDeliveryVoucher,
        List<PreviewErrorDto> errors,
        PreviewVoucherDto orderVoucher,
        PreviewVoucherDto deliveryVoucher,
        boolean ready
) {
}
