package com.nkduy.restaurant_application.order2.dto.response;

import com.nkduy.restaurant_application.branch.dto.response.BranchInfoResponse;
import com.nkduy.restaurant_application.order2.dto.CartItemResponseDto;
import com.nkduy.restaurant_application.order2.dto.PreviewErrorDto;
import com.nkduy.restaurant_application.order2.dto.PreviewVoucherDto;

import java.math.BigDecimal;
import java.util.List;

public record OrderPreviewResponse(
        BranchInfoResponse branchInfo,
        List<CartItemResponseDto> items,
        BigDecimal subtotal,
        BigDecimal deliveryFee,
        BigDecimal deliveryDiscount,
        BigDecimal total,
        PreviewVoucherDto orderVoucher,
        PreviewVoucherDto deliveryVoucher,
        List<PreviewErrorDto> errors,
        Boolean readyToPlaceOrder,
        Double km
) {
}
