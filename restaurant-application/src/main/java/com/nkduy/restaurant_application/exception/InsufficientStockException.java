package com.nkduy.restaurant_application.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Getter
public class InsufficientStockException extends ResponseStatusException {
    private final String ingredientId;
    private final BigDecimal required;

    public InsufficientStockException(String ingredientId, BigDecimal required) {
        super(HttpStatus.CONFLICT, "Not enough ingredient in stock");
        this.ingredientId = ingredientId;
        this.required = required;
    }

}