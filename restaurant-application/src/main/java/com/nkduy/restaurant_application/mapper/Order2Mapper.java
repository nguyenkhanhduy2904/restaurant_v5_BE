package com.nkduy.restaurant_application.mapper;

import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.order2.dto.response.Order2ItemDto;
import com.nkduy.restaurant_application.order2.dto.response.OrderDetailResponse;
import com.nkduy.restaurant_application.order2.dto.response.OrderSummaryResponse;
import com.nkduy.restaurant_application.order2.dto.response.PaymentDto;
import com.nkduy.restaurant_application.order2.entity.Order;
import com.nkduy.restaurant_application.order2.entity.OrderItem;
import com.nkduy.restaurant_application.order2.entity.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class Order2Mapper {
    private final StorageUrlService storageUrlService;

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

    public OrderDetailResponse toOrderDetailResponse(Order order){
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
                List.of(),//TODO: fix this when already finish voucher
                List.of(),
//                List.of(order.getUserOrderVoucher()==null? "" :order.getUserOrderVoucher().getId()),
//                List.of(order.getUserDeliveryVoucher()==null? "" :order.getUserDeliveryVoucher().getId()),
                order.getFinalPrice(),
                toPaymentDto(order.getPayment()),
                order.getOrderItems().stream().map(this::toOrder2ItemDto).toList()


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

    public Order2ItemDto toOrder2ItemDto(OrderItem item){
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
                storageUrlService.getPublicUrl(item.getProduct().getImages().getFirst().getObjectKey())
        );
    }

//    //helper func
//    private List<String> voucherIds(UserVoucher voucher) {
//        return voucher == null || voucher.getId() == null
//                ? List.of()
//                : List.of(voucher.getId());
//    }
}
