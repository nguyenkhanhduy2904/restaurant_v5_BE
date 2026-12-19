package com.nkduy.restaurant_application.order2.dto;

import com.nkduy.restaurant_application.voucher2.entity.UserOrderVoucher;

public record VoucherCheck(
        UserOrderVoucher userVoucher,
        VoucherRejectReason reason
) {
}
