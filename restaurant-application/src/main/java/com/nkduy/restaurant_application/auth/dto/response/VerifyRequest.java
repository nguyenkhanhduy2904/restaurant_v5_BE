package com.nkduy.restaurant_application.auth.dto.response;

public record VerifyRequest(
        String purpose,
        String otp
) {
}
