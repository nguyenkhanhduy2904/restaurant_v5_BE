package com.nkduy.restaurant_application.pricing.strategy;

import com.nkduy.restaurant_application.order2.dto.VoucherRejectReason;
import com.nkduy.restaurant_application.pricing.model.LineInput;
import com.nkduy.restaurant_application.pricing.model.LineResult;
import com.nkduy.restaurant_application.pricing.model.OrderInput;
import com.nkduy.restaurant_application.pricing.model.OrderResult;
import com.nkduy.restaurant_application.pricing.voucher.OrderPercentageDiscount;
import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderPercentageDiscountStrategy implements VoucherStrategy {

    private final ObjectMapper objectMapper;

    @Override
    public VoucherType type() {
        return VoucherType.PERCENTAGE_OFF_ORDER;
    }

    @Override
    public void validate(JsonNode raw) {
        OrderPercentageDiscount discount = objectMapper.convertValue(raw, OrderPercentageDiscount.class);
        if (discount.percentage() == null ||
                discount.percentage().compareTo(BigDecimal.ZERO) <= 0 ||
                discount.percentage().compareTo(BigDecimal.valueOf(100)) > 0) {

            throw new IllegalArgumentException(
                    "Percentage must be greater than 0 and at most 100"
            );
        }
    }

    @Override
    public OrderResult apply(OrderResult current, JsonNode raw) {
        OrderPercentageDiscount discount = objectMapper.convertValue(raw, OrderPercentageDiscount.class);




        BigDecimal totalPriceBeforeDiscount = current.subTotal();

        BigDecimal totalDiscount = totalPriceBeforeDiscount
                .multiply(discount.percentage())
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

        List<LineResult> lineResults = new ArrayList<>();
        BigDecimal distributedDiscount = BigDecimal.ZERO;

        int highestIndex = -1;
        BigDecimal highestValue = BigDecimal.ZERO;

        for(LineResult line : current.lines()){

            if(highestIndex ==-1 || line.lineTotal().compareTo(highestValue) > 0){
                highestValue = line.lineTotal();
                highestIndex = lineResults.size();
            }



            BigDecimal lineDiscount = line.lineTotal().multiply(discount.percentage()).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

            distributedDiscount = distributedDiscount.add(lineDiscount);

            LineResult lineResult = new LineResult(
                    line.lineId(),
                    line.productId(),
                    line.tagIds(),
                    line.quantity(),
                    line.unitPrice(),
                    line.lineTotal(),
                    lineDiscount,
                    line.lineTotal().subtract(lineDiscount)


            );
            lineResults.add(lineResult);

        }

        BigDecimal remainingDiscount = totalDiscount.subtract(distributedDiscount);

        if(highestIndex >=0){
            LineResult highest = lineResults.get(highestIndex);
            lineResults.set(highestIndex, new LineResult(
                            highest.lineId(),
                            highest.productId(),
                            highest.tagIds(),
                            highest.quantity(),
                            highest.unitPrice(),
                            highest.lineTotal(),
                            highest.discountedAmount().add(remainingDiscount),
                            highest.finalAmount().subtract(remainingDiscount)
                    )
            );
        }

        BigDecimal finalTotal = lineResults.stream()
                .map(LineResult::finalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(current.deliveryFee())
                .subtract(current.deliveryDiscount());


        return new OrderResult(
                lineResults,
                totalPriceBeforeDiscount,
                totalDiscount,
                current.deliveryFee(),
                current.deliveryDistance(),
                current.deliveryDiscount(),
                finalTotal,
                current.orderReject(),
                current.deliveryReject()
        );




    }

    @Override
    public VoucherRejectReason checkApplicable(OrderResult current, JsonNode raw) {
        return null;// for this strategy, we don't need to check if the userVoucher is applicable'
    }
}
