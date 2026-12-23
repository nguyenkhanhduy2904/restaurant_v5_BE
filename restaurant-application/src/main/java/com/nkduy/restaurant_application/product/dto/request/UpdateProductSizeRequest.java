package com.nkduy.restaurant_application.product.dto.request;

import com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest.ProductSizeRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateProductSizeRequest(
        @NotNull List<@Valid ProductSizeRequest> sizes
) {
}
