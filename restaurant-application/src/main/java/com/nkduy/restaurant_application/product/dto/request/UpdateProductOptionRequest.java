package com.nkduy.restaurant_application.product.dto.request;

import com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest.ProductOptionRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateProductOptionRequest(
        @NotNull List<@Valid ProductOptionRequest> options
) {
}
