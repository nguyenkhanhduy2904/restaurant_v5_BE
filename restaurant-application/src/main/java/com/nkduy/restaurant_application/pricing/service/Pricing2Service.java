    package com.nkduy.restaurant_application.pricing.service;

    import com.nkduy.restaurant_application.order2.dto.VoucherRejectReason;
    import com.nkduy.restaurant_application.pricing.model.LineInput;
    import com.nkduy.restaurant_application.pricing.model.LineResult;
    import com.nkduy.restaurant_application.pricing.model.OrderInput;
    import com.nkduy.restaurant_application.pricing.model.OrderResult;
    import com.nkduy.restaurant_application.pricing.strategy.VoucherStrategy;
    import com.nkduy.restaurant_application.pricing.strategy.VoucherStrategyFactory;
    import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
    import com.nkduy.restaurant_application.voucher2.entity.VoucherTarget;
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

            // Apply order userVoucher if provided
            if (input.orderVoucher() != null) {
                result = applyVoucher(result, input.orderVoucher());
            }

            // Apply delivery userVoucher if provided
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

            VoucherRejectReason rejectReason = strategy.checkApplicable(current, raw);
            if(rejectReason == null){
                return strategy.apply(current, raw);

            }
            else{
                if(voucher.getTarget() == VoucherTarget.ORDER){
                    return new OrderResult(
                            current.lines(),
                            current.subTotal(),
                            current.orderDiscount(),
                            current.deliveryFee(),
                            current.deliveryDistance(),
                            current.deliveryDiscount(),
                            current.total(),
                            rejectReason,
                            current.deliveryReject()
                    );
                }
                else{
                    return new OrderResult(
                            current.lines(),
                            current.subTotal(),
                            current.orderDiscount(),
                            current.deliveryFee(),
                            current.deliveryDistance(),
                            current.deliveryDiscount(),
                            current.total(),
                            current.orderReject(),
                            rejectReason
                    );
                }

            }
        }

        private OrderResult createInitialResult(OrderInput input) {
            BigDecimal subtotal = input.lines().stream()
                    .map(LineInput::lineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal deliveryFee = input.deliveryFee() != null
                    ? input.deliveryFee()
                    : BigDecimal.ZERO;

            BigDecimal deliveryDistance = input.deliveryDistance() != null
                    ? BigDecimal.valueOf(input.deliveryDistance())
                    : null; // or BigDecimal.ZERO, see below

            return new OrderResult(
                    input.lines().stream()
                            .map(line -> new LineResult(
                                    line.lineId(),
                                    line.productId(),
                                    line.tagIds(),
                                    line.quantity(),
                                    line.unitPrice(),
                                    line.lineTotal(),
                                    BigDecimal.ZERO,
                                    line.lineTotal()
                            ))
                            .toList(),
                    subtotal,
                    BigDecimal.ZERO,
                    deliveryFee,
                    deliveryDistance,
                    BigDecimal.ZERO,
                    subtotal.add(deliveryFee),
                    null,
                    null
            );
        }


    }
