package com.nkduy.restaurant_application.voucher2.dto.response;

import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;
import com.nkduy.restaurant_application.voucher2.entity.VoucherTarget;

import java.time.Instant;

public record VoucherResponse(
        String voucherId,
        String voucherName,
        String voucherCode,
        String description,
        String voucherStatus,
        VoucherType voucherType,
        VoucherTarget voucherTarget,
        Instant startAt,
        Instant endAt,
        String userVoucherStatus,
        String userVoucherId
) {
}
