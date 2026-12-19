package com.nkduy.restaurant_application.pricing.strategy;

import com.nkduy.restaurant_application.order2.dto.VoucherRejectReason;
import com.nkduy.restaurant_application.pricing.model.OrderInput;
import com.nkduy.restaurant_application.pricing.model.OrderResult;
import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;

public interface VoucherStrategy{
    VoucherType type();

    void validate(JsonNode raw);

    OrderResult apply(OrderResult current, JsonNode raw);

    VoucherRejectReason checkApplicable(OrderResult current, JsonNode raw);

}


