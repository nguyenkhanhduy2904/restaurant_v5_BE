package com.nkduy.restaurant_application.voucher2.dto.response;

import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;
import com.nkduy.restaurant_application.voucher2.entity.VoucherTarget;

import java.time.Instant;

public record ClaimVoucherResponse(
        String voucherName,
        VoucherType voucherType,
        Instant startAt,
        Instant endAt,
        String status,
        VoucherTarget voucherTarget
) {
}
