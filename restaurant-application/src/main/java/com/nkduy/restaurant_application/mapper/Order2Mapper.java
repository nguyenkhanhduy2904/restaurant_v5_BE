package com.nkduy.restaurant_application.mapper;

import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.order2.dto.response.*;
import com.nkduy.restaurant_application.order2.entity.Order;
import com.nkduy.restaurant_application.order2.entity.OrderItem;
import com.nkduy.restaurant_application.order2.entity.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class Order2Mapper {
    private final StorageUrlService storageUrlService;
    private final Voucher2Mapper voucher2Mapper;

    public OrderSummaryResponse toOrderSummaryResponse(Order order){
        return new OrderSummaryResponse(
                order.getId(),
                order.getStatus(),
                order.getFinalPrice(),
                order.getPayment().getPaymentMethod(),
                order.getPayment().getPaymentStatus(),
                order.getCreatedAt()
        );
    }

    public OrderDetailResponse toOrderDetailResponse(Order order) {
        return toOrderDetailResponse(order, Map.of());
    }

    public OrderDetailResponse toOrderDetailResponse(Order order, Map<String, ItemStock> stockByItemId){
        return toOrderDetailResponse(order, stockByItemId, Set.of());
    }

    /** @param reviewedItemIds order item ids that already have a review */
    public OrderDetailResponse toOrderDetailResponse(
            Order order,
            Map<String, ItemStock> stockByItemId,
            Set<String> reviewedItemIds){
            return new OrderDetailResponse(
                    order.getId(),
                    order.getUser().getId(),
                    order.getBranch().getId(),
                    order.getPriceBeforeDiscount(),
                    order.getTotalItem(),
                    order.getStatus(),
                    order.getAddress(),
                    order.getLongitude().doubleValue(),
                    order.getLatitude().doubleValue(),
                    order.getCreatedAt(),
                    order.getContactPhone(),
                    order.getContactName(),
                    order.getDeliveryFee(),
                    order.getDeliveryDiscount(),
                    order.getOrderDiscounted(),
                    order.getUserOrderVoucher() == null
                            ? null
                            : voucher2Mapper.toVoucherResponse(order.getUserOrderVoucher().getVoucher(),order.getUserOrderVoucher().getStatus(), order.getUserOrderVoucher().getId() ),

                    order.getUserDeliveryVoucher() == null
                            ? null
                            : voucher2Mapper.toVoucherResponse(order.getUserDeliveryVoucher().getVoucher(),order.getUserDeliveryVoucher().getStatus(), order.getUserDeliveryVoucher().getId() ),
    //                List.of(order.getUserOrderVoucher()==null? "" :order.getUserOrderVoucher().getId()),
    //                List.of(order.getUserDeliveryVoucher()==null? "" :order.getUserDeliveryVoucher().getId()),
                    order.getFinalPrice(),
                    toPaymentDto(order.getPayment()),
                    order.getOrderItems().stream()
                            .map(item -> toOrder2ItemDto(
                                    item,
                                    stockByItemId.get(item.getId()),
                                    reviewedItemIds.contains(item.getId())))
                            .toList(),
                    order.getDeliveryDistance().doubleValue()


            );
    }


    public PaymentDto toPaymentDto (Payment payment){
        return new PaymentDto(
                payment.getId(),
                payment.getPaymentStatus(),
                payment.getPaymentMethod(),
                payment.getTransactionRef(),
                payment.getUpdatedAt(),
                payment.getRefundStatus()
        );
    }

    public Order2ItemDto toOrder2ItemDto(OrderItem item, ItemStock itemStock, boolean reviewed){
        return new Order2ItemDto(
                item.getId(),
                item.getName(),
                item.getQuantity(),
                item.getSubtotal(),
                item.getDiscounted(),
                item.getUnitPrice(),
                item.getProduct().getId(),
                item.getNote(),
                item.getSizeName(),
                item.getSizeAdditionPrice(),
                item.getOptionNames(),
                storageUrlService.getPublicUrl(item.getProduct().getImages().getFirst().getObjectKey()),
                itemStock,
                reviewed

        );
    }


}
