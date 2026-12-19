package com.nkduy.restaurant_application.mapper;

import com.nkduy.restaurant_application.voucher2.dto.response.VoucherResponse;
import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
import org.springframework.stereotype.Component;

@Component
public class Voucher2Mapper {
    public VoucherResponse toVoucherResponse (OrderVoucher voucher, String userVoucherStatus, String userVoucherId){
        return new VoucherResponse(
                voucher.getId(),
                voucher.getName(),
                voucher.getCode(),
                voucher.getDescription(),
                voucher.getStatus(),
                voucher.getDiscountType(),
                voucher.getTarget(),
                voucher.getStartAt(),
                voucher.getEndAt(),
                userVoucherStatus,
                userVoucherId
        );
    }

    public VoucherResponse toVoucherResponse (OrderVoucher voucher){
        return toVoucherResponse(voucher, null, null);
    }
}
