package com.nkduy.restaurant_application.user.dto.response;

import java.util.List;

public record UserInfoResponse(
        String id,
        String displayName,
        String role,
        String status,
        String phone,
        String gender,
        String avatarUrl,
        List<AddressResponse> addresses,
        Boolean isVerify

) {
}
