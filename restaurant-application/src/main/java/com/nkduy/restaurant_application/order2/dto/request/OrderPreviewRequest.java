package com.nkduy.restaurant_application.order2.dto.request;

import com.nkduy.restaurant_application.order2.dto.CartItemRequestDto;

import java.util.List;

public record OrderPreviewRequest(
        String branchId,
        String address,
        String phone,
        String contactName,
        Double longitude,
        Double latitude,
        List<String> userVoucherId,
        List<CartItemRequestDto> items
) {
}
