package com.nkduy.restaurant_application.auth.dto.request;

public record ChangePassRequest(
        String oldPass,
        String newPass
) {
}
