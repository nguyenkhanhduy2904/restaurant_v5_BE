package com.nkduy.restaurant_application.voucher2.dto.response;

import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;
import com.nkduy.restaurant_application.voucher2.entity.VoucherTarget;

import java.time.Instant;

public record CreateVoucher2Response(
        String voucherId,
        String voucherCode,
        String voucherName,
        String desc,
        VoucherType type,
        VoucherTarget target,
        Instant startAt,
        Instant endAt,
        String status
) {
}
