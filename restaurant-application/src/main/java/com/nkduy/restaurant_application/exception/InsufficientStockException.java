package com.nkduy.restaurant_application.exception;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
public class InsufficientStockException extends ApiException {
    private final String ingredientId;
    private final BigDecimal required;

    public InsufficientStockException(String ingredientId, BigDecimal required) {
        super(ErrorCode.INSUFFICIENT_STOCK, Map.of("ingredientId", ingredientId, "required", required));
        this.ingredientId = ingredientId;
        this.required = required;
    }

}