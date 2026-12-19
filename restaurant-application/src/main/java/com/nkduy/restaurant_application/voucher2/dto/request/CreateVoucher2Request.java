package com.nkduy.restaurant_application.voucher2.dto.request;

import com.nkduy.restaurant_application.voucher.model.VoucherRules;
import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;
import com.nkduy.restaurant_application.voucher2.entity.VoucherTarget;

import java.time.Instant;
import java.util.Map;

public record CreateVoucher2Request(
        String voucherName,
        VoucherType voucherType,
        VoucherTarget voucherTarget,
        String description,
        String code,
        Instant startAt,
        Instant endAt,
        Integer maxClaim,
//        Integer maxDiscount,
        VoucherRules rules,
        Map<String, Object> params
) {
}
