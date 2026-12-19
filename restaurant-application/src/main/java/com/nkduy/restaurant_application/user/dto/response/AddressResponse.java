package com.nkduy.restaurant_application.user.dto.response;

import java.math.BigDecimal;

public record AddressResponse(
        String id,
        String name,
        String address,
        Boolean isDefault,
        BigDecimal longitude,
        BigDecimal latitude
) {
}
