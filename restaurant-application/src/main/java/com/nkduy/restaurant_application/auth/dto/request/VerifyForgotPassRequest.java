package com.nkduy.restaurant_application.auth.dto.request;

import com.nkduy.restaurant_application.auth.dto.response.VerifyRequest;

public record VerifyForgotPassRequest(
        String newPass,
        String email,
        VerifyRequest verifyRequest
) {
}
