package com.nkduy.restaurant_application.vnpay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record VnPayTestRequest(
        @NotNull
        @DecimalMin("1.00")
        BigDecimal amount
) {
}
