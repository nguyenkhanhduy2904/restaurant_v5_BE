package com.nkduy.restaurant_application.pricing.service;

import com.nkduy.restaurant_application.pricing.model.LineInput;
import com.nkduy.restaurant_application.pricing.model.LineResult;
import com.nkduy.restaurant_application.pricing.model.OrderInput;
import com.nkduy.restaurant_application.pricing.model.OrderResult;
import com.nkduy.restaurant_application.pricing.strategy.VoucherStrategy;
import com.nkduy.restaurant_application.pricing.strategy.VoucherStrategyFactory;
import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class Pricing2Service {
    private final VoucherStrategyFactory voucherStrategyFactory;
    private final ObjectMapper objectMapper;



    public OrderResult calculate(OrderInput input) {
        OrderResult result = createInitialResult(input);

        // Apply order voucher if provided
        if (input.orderVoucher() != null) {
            result = applyVoucher(result, input.orderVoucher());
        }

        // Apply delivery voucher if provided
        if (input.deliveryVoucher() != null) {
            result = applyVoucher(result, input.deliveryVoucher());
        }

        return result;
    }

    private OrderResult applyVoucher(OrderResult current, OrderVoucher voucher) {
        VoucherStrategy strategy = voucherStrategyFactory
                .getStrategy(voucher.getDiscountType());

        JsonNode raw = objectMapper.valueToTree(voucher.getParam());

        strategy.validate(raw);

        return strategy.apply(current, raw);
    }

    private OrderResult createInitialResult(OrderInput input) {
        BigDecimal subtotal = input.lines().stream()
                .map(LineInput::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new OrderResult(
                input.lines().stream()
                        .map(line -> new LineResult(
                                line.lineId(),
                                line.lineTotal(),
                                BigDecimal.ZERO,
                                line.lineTotal()
                        ))
                        .toList(),
                subtotal,
                BigDecimal.ZERO,
                input.deliveryFee(),
                BigDecimal.ZERO,
                subtotal.add(input.deliveryFee())
        );
    }


}
