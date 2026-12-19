package com.nkduy.restaurant_application.pricing.strategy;

import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class VoucherStrategyFactory {
    private final Map<VoucherType, VoucherStrategy> strategies;

    public VoucherStrategyFactory(List<VoucherStrategy> strategyList) {
        this.strategies = strategyList.stream().collect(Collectors.toMap(VoucherStrategy::type, strategy -> strategy));
    }

    public VoucherStrategy getStrategy(VoucherType type) {

        VoucherStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported userVoucher type: " + type);
        }
        return strategy;
    }
}
