package com.nkduy.restaurant_application.pricing.strategy;

import com.nkduy.restaurant_application.order2.dto.VoucherRejectReason;
import com.nkduy.restaurant_application.pricing.model.OrderResult;
import com.nkduy.restaurant_application.pricing.voucher.DeliveryFlatDiscountUnderKm;
import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DeliveryFlatDiscountUnderKmStrategy implements VoucherStrategy{

    private final ObjectMapper objectMapper;
    @Override
    public VoucherType type() {
        return VoucherType.DELIVERY_FLAT_DISCOUNT_UNDER_KM;
    }

    @Override
    public void validate(JsonNode raw) {
        DeliveryFlatDiscountUnderKm discountBeforeKm = objectMapper.convertValue(raw, DeliveryFlatDiscountUnderKm.class);
        if(discountBeforeKm.discountAmount() == null || discountBeforeKm.discountAmount().compareTo(BigDecimal.ZERO) <0){
            throw new IllegalArgumentException("Discount amount must be greater than 0");
        }
        if(discountBeforeKm.km() == null || discountBeforeKm.km() <0 ){
            throw new IllegalArgumentException("Km must be greater than 0");
        }
        if(discountBeforeKm.km() > 20){
            throw new IllegalArgumentException("Km must be less than 20");
        }

    }

    @Override
    public OrderResult apply(OrderResult current, JsonNode raw) {
        DeliveryFlatDiscountUnderKm p = objectMapper.convertValue(raw, DeliveryFlatDiscountUnderKm.class);

        BigDecimal fee = current.deliveryFee();
        BigDecimal discount = p.discountAmount().min(fee);       // never more than the fee
        BigDecimal finalTotal = current.total().subtract(discount);

        return new OrderResult(
                current.lines(),
                current.subTotal(),
                current.orderDiscount(),
                fee,                           // stays the original fee, the discount is shown separately
                current.deliveryDistance(),
                discount,
                finalTotal,
                current.orderReject(),
                current.deliveryReject());
    }

    @Override
    public VoucherRejectReason checkApplicable(OrderResult current, JsonNode raw) {
        DeliveryFlatDiscountUnderKm p = objectMapper.convertValue(raw, DeliveryFlatDiscountUnderKm.class);

        BigDecimal distance = current.deliveryDistance();
        if (distance == null) {
            return VoucherRejectReason.FAILED_TO_APPLY;   // distance couldn't be calculated TODO: should be another reject enum
        }
        if (distance.compareTo(BigDecimal.valueOf(p.km())) >= 0) {
            return VoucherRejectReason.REJECTED;   // too far for this voucher TODO: should be another reject enum
        }
        return null;
    }
}
