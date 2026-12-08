package com.nkduy.restaurant_application.pricing.model;

import java.math.BigDecimal;
import java.util.List;

public record LineInput(
        String lineId,
        String productId,
        List<String> tagIds,          // for future ITEM/CATEGORY vouchers
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {

}
