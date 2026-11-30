package com.nkduy.restaurant_application.order2.dto;

import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;

import java.math.BigDecimal;
import java.util.Map;

public record PreviewVoucherDto(
        String userVoucherId,
        String name,
        String desc,
        VoucherType type,// temp, might change later
        VoucherApplyStatus status,
        BigDecimal totalDiscountAmount,
        Map<String, BigDecimal> discountAmountByLineId,// lineId -> discountAmount
        VoucherRejectReason rejectReason,
        String message

) {
}


