package com.nkduy.restaurant_application.order2.service;

import com.nkduy.restaurant_application.branch.entity.Branch;
import com.nkduy.restaurant_application.branch.entity.BranchStatus;
import com.nkduy.restaurant_application.branch.repository.BranchRepository;
import com.nkduy.restaurant_application.exception.OutOfRangeDeliveryException;
import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.mapper.BranchMapper;
import com.nkduy.restaurant_application.mapper.Order2Mapper;
import com.nkduy.restaurant_application.order2.dto.*;
import com.nkduy.restaurant_application.order2.dto.request.OrderCreateRequest;
import com.nkduy.restaurant_application.order2.dto.request.OrderPreviewRequest;
import com.nkduy.restaurant_application.order2.dto.response.OrderCreateResponse;
import com.nkduy.restaurant_application.order2.dto.response.OrderDetailResponse;
import com.nkduy.restaurant_application.order2.dto.response.OrderPreviewResponse;
import com.nkduy.restaurant_application.order2.dto.response.OrderSummaryResponse;
import com.nkduy.restaurant_application.order2.entity.Order;
import com.nkduy.restaurant_application.order2.entity.OrderItem;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;
import com.nkduy.restaurant_application.order2.entity.Payment;
import com.nkduy.restaurant_application.order2.repository.Order2Repository;
import com.nkduy.restaurant_application.pricing.model.LineInput;
import com.nkduy.restaurant_application.pricing.model.LineResult;
import com.nkduy.restaurant_application.pricing.model.OrderInput;
import com.nkduy.restaurant_application.pricing.model.OrderResult;
import com.nkduy.restaurant_application.pricing.service.Pricing2Service;
import com.nkduy.restaurant_application.product.entity.*;
import com.nkduy.restaurant_application.product.repository.ProductRepository;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.repository.UserRepository;
import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
import com.nkduy.restaurant_application.voucher2.entity.UserOrderVoucher;
import com.nkduy.restaurant_application.voucher2.repository.UserVoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toSet;

@Service
@RequiredArgsConstructor
public class Order2Service {
    private final BranchRepository branchRepository;
    private final BranchMapper branchMapper;
    private final ProductRepository productRepository;
    private final StorageUrlService storageUrlService;
    private final Delivery2Service delivery2Service;
    private final UserRepository userRepository;
    private final Order2Repository order2Repository;
    private final Order2Mapper order2Mapper;
    private final UserVoucherRepository userVoucherRepository;

    private final Pricing2Service pricingService;


    @Transactional(readOnly = true)
    public OrderPreviewResponse previewOrder(OrderPreviewRequest request) {
        List<PreviewErrorDto> errors = new ArrayList<>();

        Branch branch = null;
        boolean addressMissing = request.latitude() == null || request.longitude() == null;

        if(addressMissing){
            errors.add(new PreviewErrorDto(null, "Address required", PreviewErrorCode.ADDRESS_REQUIRED));
        }
        if(request.phone() == null || request.phone().isBlank()){
            errors.add(new PreviewErrorDto(null, "Phone required", PreviewErrorCode.PHONE_REQUIRED));
        }

        if (request.branchId() != null && !request.branchId().isBlank()) {
            branch = branchRepository.findById(request.branchId()).orElse(null);
            if (branch == null) {
                errors.add(new PreviewErrorDto(null, "Branch not found", PreviewErrorCode.BRANCH_NOT_FOUND));
            } else if (branch.getStatus() == BranchStatus.INACTIVE) {
                errors.add(new PreviewErrorDto(null, "Branch unavailable", PreviewErrorCode.BRANCH_CLOSED));
                branch = null;                      // don't show or price with an unusable branch
            }
        } else if (request.branchId() == null || request.branchId().isBlank()) {
            errors.add(new PreviewErrorDto(null, "Branch required", PreviewErrorCode.BRANCH_REQUIRED));
        }

        List<CartItemResponseDto> itemLines = priceItems(request.items(), errors);

//        BigDecimal subTotal = itemLines.stream()
//                .filter(CartItemResponseDto::valid)
//                .map(CartItemResponseDto::lineTotal)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);



        BigDecimal deliveryFee = null;
        Double km = null;

        if (branch != null && !addressMissing) {
            try {
                km = delivery2Service.distanceKm(
                        branch.getLatitude().doubleValue(), branch.getLongitude().doubleValue(),
                        request.latitude(), request.longitude());
                deliveryFee = BigDecimal.valueOf(delivery2Service.fee(km));
            } catch (OutOfRangeDeliveryException e) {
                errors.add(new PreviewErrorDto(null, "Address is too far for delivery",
                        PreviewErrorCode.OUT_OF_DELIVERY_RANGE));
            } catch (RuntimeException e) {   // TrackAsia down, timeout, bad response
                errors.add(new PreviewErrorDto(null, "Cannot calculate delivery fee right now",
                        PreviewErrorCode.DELIVERY_FEE_UNAVAILABLE));
            }
        }

        UserOrderVoucher userOrderVoucher = null;
        UserOrderVoucher userDeliveryVoucher = null;
        OrderVoucher orderVoucher = null;
        OrderVoucher deliveryVoucher = null;

        if(request.userOrderVoucherId() != null && !request.userOrderVoucherId().isBlank()){
            userOrderVoucher = userVoucherRepository.findById(request.userOrderVoucherId()).orElse(null);
        }
        if(request.userDeliveryVoucherId() != null && !request.userDeliveryVoucherId().isBlank()){
            userDeliveryVoucher = userVoucherRepository.findById(request.userDeliveryVoucherId()).orElse(null);
        }

        if(userOrderVoucher !=null && userOrderVoucher.getStatus().equals("UNUSED")){
            orderVoucher = userOrderVoucher.getVoucher();
        }
        if(userDeliveryVoucher !=null && userDeliveryVoucher.getStatus().equals("UNUSED")){
            deliveryVoucher = userDeliveryVoucher.getVoucher();
        }




        List<PreviewVoucherDto> previewVoucher = new ArrayList<>();//TODO: a way to add voucher to the preview order

        List<LineInput> lineInputs = new ArrayList<>();
        for (CartItemResponseDto item : itemLines) {
            if(item.valid()){
                LineInput lineInput = new LineInput(
                        item.lineId(),
                        item.productId(),
                        List.of(),//TODO: make a method to get tags from product id
                        item.quantity(),
                        item.unitPrice(),
                        item.lineTotal()
                );
                lineInputs.add(lineInput);
            }
        }

        OrderInput orderInput = new OrderInput(
                lineInputs,
                deliveryFee == null ? BigDecimal.ZERO : deliveryFee,
                km,
                orderVoucher,
                deliveryVoucher
        );

        OrderResult result = pricingService.calculate(orderInput);




//        BigDecimal totalDiscount = previewVoucher.stream()
//                .filter(v -> v.status() == VoucherApplyStatus.APPLIED)
//                .map(PreviewVoucherDto::totalDiscountAmount)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal fee = deliveryFee == null ? BigDecimal.ZERO : deliveryFee;
//        BigDecimal totalPrice = subTotal.add(fee).subtract(totalDiscount).max(BigDecimal.ZERO);


        boolean isReady = errors.isEmpty() && !itemLines.isEmpty()
                && !addressMissing && branch != null && deliveryFee != null;

        List<CartItemResponseDto> pricedItems =
                applyPricingToItems(itemLines, result.lines());

        return new OrderPreviewResponse(
                branch == null ? null : branchMapper.toBranchInfoResponse(branch),
                pricedItems,
                result.subTotal(),
                deliveryFee,
                result.deliveryDiscount(),
                result.total(),
                previewVoucher,
                errors,
                isReady
        );
    }

    private List<CartItemResponseDto> applyPricingToItems(List<CartItemResponseDto> items, List<LineResult> results){

        Map<String, LineResult> itemMap = results.stream().collect(Collectors.toMap(LineResult::lineId, lineResult -> lineResult));

        return items.stream().map(
                item -> {
                    if(!item.valid()){
                        return item;
                    }
                    LineResult result = itemMap.get(item.lineId());
                    if(result == null){
                        throw new IllegalStateException("Line result not found for item " + item.lineId());
                    }

                    return new CartItemResponseDto(
                            item.lineId(),
                            item.thumbnailUrl(),
                            item.productId(),
                            item.productName(),
                            item.sizeName(),
                            item.optionItemNames(),
                            item.quantity(),
                            item.note(),
                            item.unitPrice(),
                            item.lineTotal(),
                            result.discountedAmount(),
                            result.finalAmount(),
                            item.valid(),
                            item.errors()
                    );

                }
        ).toList();
    }



    private List<CartItemResponseDto> priceItems(List<CartItemRequestDto> items, List<PreviewErrorDto> errors){
        if(items == null || items.isEmpty()){
            errors.add(new PreviewErrorDto(null, "Cart is empty", PreviewErrorCode.EMPTY_CART));
            return List.of(); //return an empty cart item response list
        }

        Set<String> productIds = items.stream().map(CartItemRequestDto::productId).collect(toSet());//extract every product in items, duplicate product not show up twice
        Map<String, Product> products = productRepository.findAllById(productIds).stream().collect(Collectors.toMap(Product::getId, product -> product));


        List<CartItemResponseDto> response = new ArrayList<>();

        for (CartItemRequestDto item : items) {
            List<PreviewErrorDto> lineErrors = new ArrayList<>();
            CartItemResponseDto line = priceLine(item, products.get(item.productId()), lineErrors);
            errors.addAll(lineErrors);      // keep the top-level list too, so readiness still works
            response.add(line);             // valid or not
    }
        return response;
    }

    private CartItemResponseDto priceLine(CartItemRequestDto item, Product product, List<PreviewErrorDto> lineErrors){
        if(product == null || product.getStatus() == ProductStatus.INACTIVE){
            lineErrors.add(new PreviewErrorDto(item.lineId(), "Product unavailable", PreviewErrorCode.PRODUCT_UNAVAILABLE));
            return invalidLine(item, product, null, lineErrors);
        }
        if (item.quantity() == null || item.quantity() <= 0) {
            lineErrors.add(new PreviewErrorDto(item.lineId(), "Invalid quantity", PreviewErrorCode.INVALID_QUANTITY));
            return invalidLine(item, product, null, lineErrors);
        }

        //check size
        String sizeName = null;
        BigDecimal additionPrice = BigDecimal.ZERO;

        if(item.sizeId()!=null && !item.sizeId().isBlank()){
            ProductSize size = product.getSizes().stream().filter(s -> s.getId().equals(item.sizeId())).findFirst().orElse(null);
            if (size == null){
                lineErrors.add(new PreviewErrorDto(item.lineId(), "Invalid size", PreviewErrorCode.INVALID_SIZE));
                return invalidLine(item, product, sizeName, lineErrors);

            }

            sizeName = size.getSizeName();
            additionPrice = additionPrice.add(size.getAdditionPrice());

        }

        else if(!product.getSizes().isEmpty()){
            lineErrors.add(new PreviewErrorDto(item.lineId(), "Size required", PreviewErrorCode.SIZE_REQUIRED));
            return invalidLine(item, product, sizeName, lineErrors);

        }

        //check option
        List<String> optionItemNames = new ArrayList<>();

        Set<String> selectedOptionItemIds = item.optionItemIds() == null ? Set.of()
                : new HashSet<>(item.optionItemIds());

        Set<String> validIds = new HashSet<>();

        for (ProductOption option : product.getOptions()) {
            boolean hasSelection = false;

            for (ProductOptionItem oi : option.getItems()) {
                validIds.add(oi.getId());
                if (selectedOptionItemIds.contains(oi.getId())) {
                    hasSelection = true;
                    optionItemNames.add(oi.getName());
                }
            }
            if (option.getIsRequire() && !hasSelection) {
                lineErrors.add(new PreviewErrorDto(item.lineId(),
                        "Please choose " + option.getName(), PreviewErrorCode.OPTION_REQUIRED));
            }
        }

        // anything sent that isn't an option item of this product
        if (!validIds.containsAll(selectedOptionItemIds)) {
            lineErrors.add(new PreviewErrorDto(item.lineId(), "Invalid option", PreviewErrorCode.INVALID_OPTION));
        }

        if (!lineErrors.isEmpty()) {
            return invalidLine(item, product, sizeName, lineErrors);
        }

        BigDecimal finalUnitPrice = product.getUnitPrice();//TODO: fix this so it wont confuse with actual unit price (done)
        BigDecimal lineTotal = finalUnitPrice.multiply(BigDecimal.valueOf(item.quantity()));

        return new CartItemResponseDto(item.lineId(),imageUrl(product), product.getId(), product.getName(), sizeName,
                optionItemNames, item.quantity(), item.note(),
                finalUnitPrice, lineTotal, BigDecimal.ZERO, lineTotal,
                true, List.of());

    }

    private CartItemResponseDto invalidLine(CartItemRequestDto item, Product product, String sizeName,
                                            List<PreviewErrorDto> lineErrors) {
        return new CartItemResponseDto(item.lineId(),imageUrl(product) ,item.productId(),
                product == null ? null : product.getName(), sizeName,
                List.of(), item.quantity(), item.note(),
                null, null, null, null,
                false, List.copyOf(lineErrors));
    }

    private String imageUrl(Product product) {
        if (product == null || product.getImages().isEmpty()) return null;
        return storageUrlService.getPublicUrl(product.getImages().getFirst().getObjectKey());
    }

    @Transactional
    public OrderCreateResponse createOrder(String userId,OrderCreateRequest request) {
        List<PreviewErrorDto> errors = new ArrayList<>();
        Branch branch = null;
        boolean addressMissing = request.previewRequest().latitude() == null || request.previewRequest().longitude() == null;

        if(addressMissing){
            errors.add(new PreviewErrorDto(null, "Address required", PreviewErrorCode.ADDRESS_REQUIRED));
        }

        if(request.previewRequest().phone() == null || request.previewRequest().phone().isBlank()){
            errors.add(new PreviewErrorDto(null, "Phone required", PreviewErrorCode.PHONE_REQUIRED));
        }


        if (request.previewRequest().branchId() != null && !request.previewRequest().branchId().isBlank()) {
            branch = branchRepository.findById(request.previewRequest().branchId()).orElse(null);
            if (branch == null) {
                errors.add(new PreviewErrorDto(null, "Branch not found", PreviewErrorCode.BRANCH_NOT_FOUND));
            } else if (branch.getStatus() == BranchStatus.INACTIVE) {
                errors.add(new PreviewErrorDto(null, "Branch unavailable", PreviewErrorCode.BRANCH_CLOSED));
                branch = null;                      // don't show or price with an unusable branch
            }
        } else if (request.previewRequest().branchId() == null || request.previewRequest().branchId().isBlank()) {
            errors.add(new PreviewErrorDto(null, "Branch required", PreviewErrorCode.BRANCH_REQUIRED));
        }

        List<CartItemResponseDto> itemLines = priceItems(request.previewRequest().items(), errors);

        BigDecimal subTotal = itemLines.stream()
                .filter(CartItemResponseDto::valid)
                .map(CartItemResponseDto::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal deliveryFee = null;
        Double km = null;

        if (branch != null && !addressMissing) {
            try {
                km = delivery2Service.distanceKm(
                        branch.getLatitude().doubleValue(), branch.getLongitude().doubleValue(),
                        request.previewRequest().latitude(), request.previewRequest().longitude());
                deliveryFee = BigDecimal.valueOf(delivery2Service.fee(km));
            } catch (OutOfRangeDeliveryException e) {
                errors.add(new PreviewErrorDto(null, "Address is too far for delivery",
                        PreviewErrorCode.OUT_OF_DELIVERY_RANGE));
            } catch (RuntimeException e) {   // TrackAsia down, timeout, bad response
                errors.add(new PreviewErrorDto(null, "Cannot calculate delivery fee right now",
                        PreviewErrorCode.DELIVERY_FEE_UNAVAILABLE));
            }
        }

        List<PreviewVoucherDto> previewVoucher = new ArrayList<>();//TODO: a way to add voucher to the preview order

        BigDecimal totalDiscount = previewVoucher.stream()
                .filter(v -> v.status() == VoucherApplyStatus.APPLIED)
                .map(PreviewVoucherDto::totalDiscountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal fee = deliveryFee == null ? BigDecimal.ZERO : deliveryFee;
        BigDecimal totalPrice = subTotal.add(fee).subtract(totalDiscount).max(BigDecimal.ZERO);

        User user = userRepository.findById(userId).orElse(null);
        if(user == null){
            errors.add(new PreviewErrorDto(null, "Cant find user", PreviewErrorCode.CANT_FIND_USER));
        }




        boolean isReady = errors.isEmpty() && !itemLines.isEmpty()
                && !addressMissing && branch != null && deliveryFee != null;

        if(!isReady){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order preview request "+" errors: " +errors);
        }


        List<OrderItem> orderItems = new ArrayList<>();

        Set<String> productIds = itemLines.stream().map(CartItemResponseDto::productId).collect(toSet());
        Map<String, Product> products = productRepository.findAllById(productIds).stream().collect(Collectors.toMap(Product::getId, product -> product));





        Order order = Order.builder()

                .priceBeforeDiscount(subTotal)
                .totalItem(itemLines.stream().mapToInt(CartItemResponseDto::quantity).sum())
                .address(request.previewRequest().address())
                .longitude(BigDecimal.valueOf(request.previewRequest().longitude()))
                .latitude(BigDecimal.valueOf(request.previewRequest().latitude()))

                .contactPhone(request.previewRequest().phone())
                .contactName(request.previewRequest().contactName() == null ? user.getDisplayName() : request.previewRequest().contactName())
                .user(user)
                .deliveryFee(fee)
                .deliveryDistance(BigDecimal.valueOf(km))
                .orderDiscounted(totalDiscount)
                .deliveryDiscount(BigDecimal.ZERO)//TODO: for now
                .branch(branch)
                .userOrderVoucher(null)
                .userDeliveryVoucher(null)
                .finalPrice(totalPrice)
//                .orderItems(orderItems)
//                .payments()
                .build();
        for(CartItemResponseDto item : itemLines){
            OrderItem orderItem = OrderItem.builder()

                    .name(item.productName())
                    .quantity(item.quantity())
                    .subtotal(item.lineTotal())
                    .discounted(item.reducedPrice())
                    .unitPrice(item.unitPrice())
                    .order(order)
                    .product(products.get(item.productId()))
                    .note(item.note())
                    .sizeName(item.sizeName())
                    .sizeAdditionPrice((item.lineTotal().divide(BigDecimal.valueOf(item.quantity()), 2, RoundingMode.HALF_UP)).subtract(item.unitPrice()))
                    .optionNames(new ArrayList<>(item.optionItemNames()))// use new array to be safe, it always have an array list, so it wont throw because of null
                    .build();
            orderItems.add(orderItem);
        }

        Payment payment = Payment.builder()

                .paymentMethod(request.paymentMethod())

                .order(order)
                .amount(itemLines.stream().map(CartItemResponseDto::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add))

                .transactionRef(request.transactionRef())
                .build();
        if(payment.getPaymentMethod() == PaymentMethod.VN_PAY){
            payment.setPaymentStatus(PaymentStatus.COMPLETED);
        }
        else {
            payment.setPaymentStatus(PaymentStatus.PENDING);
        }

        order.setPayment(payment);
        order.setOrderItems(orderItems);

        Order saved = order2Repository.save(order);



        return new OrderCreateResponse(
                saved.getId(),
                "Your Order have save successfully",
                saved.getCreatedAt(),
                saved.getFinalPrice(),
                saved.getOrderDiscounted(),
                saved.getDeliveryFee(),
                saved.getDeliveryDiscount()

        );
    }

    public Page<OrderSummaryResponse> getOrders(String id, OrderStatus status, Pageable pageable) {
        Page<Order> orders;
        if(status == null){
            orders = order2Repository.findByUser_Id(id, pageable);
        }else{
            orders = order2Repository.findByUser_IdAndStatus(id, status, pageable);
        }
        return orders.map(order2Mapper::toOrderSummaryResponse);

    }

    public OrderDetailResponse getOrderDetail(String id, String userId) {
        Order order = order2Repository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if(!order.getUser().getId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found (this order is not yours, delete this part after testing)");
        }
        return order2Mapper.toOrderDetailResponse(order);
    }

    @Transactional
    public OrderDetailResponse cancelOrder(String userId, String id) {
        Order order = order2Repository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if(!order.getUser().getId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found (this order is not yours, delete this part after testing)");
        }
        if(order.getStatus() != OrderStatus.PENDING){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Can't cancel order in this status");
        }
        order.setStatus(OrderStatus.CANCELLED);
        order2Repository.saveAndFlush(order);
        return order2Mapper.toOrderDetailResponse(order);
    }

    @Transactional
    public OrderDetailResponse updateStatus(String userId, String id, OrderStatus status) {
        Order order = order2Repository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if(!order.getUser().getId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found (this order is not yours, delete this part after testing)");
        }
        if(!order.getStatus().canMoveTo(status)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Can't move order to this status");
        }

        order.setStatus(status);
        order2Repository.saveAndFlush(order);
        return order2Mapper.toOrderDetailResponse(order);
    }

    @Transactional
    public OrderDetailResponse rejectOrder(String id) {
        Order order = order2Repository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if(order.getStatus() != OrderStatus.PENDING){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Can't reject order in this status");
        }
        order.setStatus(OrderStatus.REJECTED);
        order2Repository.saveAndFlush(order);
        return order2Mapper.toOrderDetailResponse(order);
    }
}
