package com.nkduy.restaurant_application.user.dto.request;

import java.math.BigDecimal;

public record AddressRequest(
        String address,
        BigDecimal longitude,
        BigDecimal latitude,
        String name,
        Boolean isDefault
) {
}
