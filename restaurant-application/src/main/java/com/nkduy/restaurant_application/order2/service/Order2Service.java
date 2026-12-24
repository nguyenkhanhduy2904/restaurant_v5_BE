package com.nkduy.restaurant_application.order2.service;

import com.nkduy.restaurant_application.exception.ApiException;
import com.nkduy.restaurant_application.exception.ErrorCode;
import com.nkduy.restaurant_application.branch.entity.Branch;
import com.nkduy.restaurant_application.branch.entity.BranchStatus;
import com.nkduy.restaurant_application.branch.repository.BranchRepository;
import com.nkduy.restaurant_application.exception.OutOfRangeDeliveryException;
import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.ingredient.repository.BranchIngredientRepository;
import com.nkduy.restaurant_application.ingredient.service.BranchIngredientService;
import com.nkduy.restaurant_application.ingredient.service.IngredientService;
import com.nkduy.restaurant_application.mapper.BranchMapper;
import com.nkduy.restaurant_application.mapper.Order2Mapper;
import com.nkduy.restaurant_application.order.repository.PaymentRepository;
import com.nkduy.restaurant_application.order2.dto.*;
import com.nkduy.restaurant_application.order2.dto.request.OrderCreateRequest;
import com.nkduy.restaurant_application.order2.dto.request.OrderPreviewRequest;
import com.nkduy.restaurant_application.order2.dto.response.*;
import com.nkduy.restaurant_application.review.repository.ReviewRepository;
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
import com.nkduy.restaurant_application.product.repository.ProductIngredientRepository;
import com.nkduy.restaurant_application.product.repository.ProductRepository;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.repository.UserRepository;
import com.nkduy.restaurant_application.vnpay.VnPayService;
import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
import com.nkduy.restaurant_application.voucher2.entity.UserOrderVoucher;
import com.nkduy.restaurant_application.voucher2.entity.VoucherTarget;
import com.nkduy.restaurant_application.voucher2.repository.UserVoucherRepository;
import com.nkduy.restaurant_application.voucher2.service.Voucher2Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toSet;

@Slf4j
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

    private final ProductIngredientRepository productIngredientRepository;
    private final BranchIngredientService branchIngredientService;

    private final Pricing2Service pricingService;
    private final Voucher2Service voucherService;

    private final VnPayService vnPayService;
    private final PaymentRepository paymentRepository;
    private final ReviewRepository reviewRepository;


    @Transactional(readOnly = true)
    public OrderPreviewResponse previewOrder(OrderPreviewRequest request, String userId) {
        Quote q = buildQuote(request, userId);
        return new OrderPreviewResponse(
                q.branch() == null ? null : branchMapper.toBranchInfoResponse(q.branch()),
                q.items(),
                q.pricing().subTotal(),
                q.deliveryFee(),
                q.pricing().deliveryDiscount(),
                q.pricing().total(),
                q.orderVoucher(),
                q.deliveryVoucher(),
                q.errors(),
                q.ready(),
                q.km());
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
                            item.sizeId(),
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
            return invalidLine(item, product, null, null, lineErrors);
        }
        if (item.quantity() == null || item.quantity() <= 0) {
            lineErrors.add(new PreviewErrorDto(item.lineId(), "Invalid quantity", PreviewErrorCode.INVALID_QUANTITY));
            return invalidLine(item, product, null, null, lineErrors);
        }

        //check size
        String sizeName = null;
        String sizeId = null;
        BigDecimal additionPrice = BigDecimal.ZERO;

        if(item.sizeId()!=null && !item.sizeId().isBlank()){
            ProductSize size = product.getActiveSizes().stream().filter(s -> s.getId().equals(item.sizeId())).findFirst().orElse(null);
            if (size == null){
                lineErrors.add(new PreviewErrorDto(item.lineId(), "Invalid size", PreviewErrorCode.INVALID_SIZE));
                return invalidLine(item, product, sizeName, sizeId, lineErrors);

            }

            sizeName = size.getSizeName();
            sizeId = size.getId();
            additionPrice = additionPrice.add(size.getAdditionPrice());

        }

        else if(!product.getActiveSizes().isEmpty()){
            lineErrors.add(new PreviewErrorDto(item.lineId(), "Size required", PreviewErrorCode.SIZE_REQUIRED));
            return invalidLine(item, product, sizeName, sizeId, lineErrors);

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
            return invalidLine(item, product, sizeName, sizeId, lineErrors);
        }

        BigDecimal unitPrice = product.getUnitPrice();               // base price
        BigDecimal finalUnitPrice = unitPrice.add(additionPrice);    // base + size surcharge
        BigDecimal lineTotal = finalUnitPrice.multiply(BigDecimal.valueOf(item.quantity()));

        return new CartItemResponseDto(item.lineId(), imageUrl(product), product.getId(), product.getName(),
                sizeName, sizeId, optionItemNames, item.quantity(), item.note(),
                unitPrice, lineTotal, BigDecimal.ZERO, lineTotal,
                true, List.of());

    }

    private CartItemResponseDto invalidLine(CartItemRequestDto item, Product product, String sizeName, String sizeid,
                                            List<PreviewErrorDto> lineErrors) {
        return new CartItemResponseDto(item.lineId(),imageUrl(product) ,item.productId(),
                product == null ? null : product.getName(), sizeName, sizeid,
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
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));

        OrderPreviewRequest pr = request.previewRequest();
        Quote q = buildQuote(pr, userId);
        if (!q.ready()) {
            throw new ApiException(ErrorCode.ORDER_NOT_READY,
                    Map.of("errors", q.errors().stream().map(e -> e.code().name()).distinct().toList()),
                    "Invalid order preview request errors: " + q.errors());
        }

        OrderResult pricing = q.pricing();
        Map<String, LineResult> lineResults = pricing.lines().stream()
                .collect(Collectors.toMap(LineResult::lineId, r -> r));

        BigDecimal orderDiscounted = pricing.lines().stream()
                .map(LineResult::discountedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .priceBeforeDiscount(pricing.subTotal())
                .totalItem(q.items().stream().mapToInt(CartItemResponseDto::quantity).sum())
                .address(pr.address())
                .longitude(BigDecimal.valueOf(pr.longitude()))
                .latitude(BigDecimal.valueOf(pr.latitude()))
                .contactPhone(pr.phone())
                .contactName(pr.contactName() == null ? user.getDisplayName() : pr.contactName())
                .user(user)
                .branch(q.branch())
                .deliveryFee(q.deliveryFee())
                .deliveryDistance(BigDecimal.valueOf(q.km()))
                .deliveryDiscount(pricing.deliveryDiscount())
                .orderDiscounted(orderDiscounted)
                .userOrderVoucher(q.userOrderVoucher())
                .userDeliveryVoucher(q.userDeliveryVoucher())
                .finalPrice(pricing.total())
                .build();

        Map<String, Product> products = productRepository
                .findAllById(q.items().stream().map(CartItemResponseDto::productId).collect(toSet()))
                .stream().collect(Collectors.toMap(Product::getId, p -> p));

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItemResponseDto item : q.items()) {
            LineResult lr = lineResults.get(item.lineId());
            orderItems.add(OrderItem.builder()
                    .name(item.productName())
                    .quantity(item.quantity())
                    .unitPrice(item.unitPrice())
                    .subtotal(item.lineTotal())
                    .discounted(lr.discountedAmount())
                    .order(order)
                    .product(products.get(item.productId()))
                    .note(item.note())
                    .sizeName(item.sizeName())
                            .sizeId(item.sizeId())
                    .sizeAdditionPrice(item.lineTotal()
                            .divide(BigDecimal.valueOf(item.quantity()), 0, RoundingMode.HALF_UP)
                            .subtract(item.unitPrice()))
                    .optionNames(new ArrayList<>(item.optionItemNames()))
                    .build());
        }

        Payment payment = Payment.builder()
                .paymentMethod(request.paymentMethod())
                .order(order)
                .amount(pricing.total())               // was: sum of lineTotal
                .transactionRef("")//can add later
                .build();


        payment.setPaymentStatus(PaymentStatus.PENDING);

        order.setPayment(payment);
        order.setOrderItems(orderItems);


        voucherService.setUsed(q.userOrderVoucher());
        voucherService.setUsed(q.userDeliveryVoucher());

        Order saved = order2Repository.save(order);
        //a flush for safe, dunno if the id already wrote or not

        String paymentUrl = null;

        if (request.paymentMethod() == PaymentMethod.VN_PAY) {
            paymentUrl = vnPayService.createPaymentUrl(
                    payment.getId(),
                    payment.getAmount()

            );
        }


        return new OrderCreateResponse(saved.getId(), "Your Order have save successfully",
                saved.getCreatedAt(), saved.getFinalPrice(), saved.getOrderDiscounted(),
                saved.getDeliveryFee(), saved.getDeliveryDiscount(), paymentUrl);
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
    public Page<OrderSummaryResponse> getBranchOrders(String id, List<OrderStatus> statuses, Pageable pageable) {
        Page<Order> ls;
        if(statuses == null){
            ls = order2Repository.findByBranch_Id(id, pageable);
        }
        else{
            ls = order2Repository.findByBranch_IdAndStatusIn(id, statuses, pageable);
        }
        return ls.map(order2Mapper::toOrderSummaryResponse);

    }

    public OrderDetailResponse getMyOrderDetail(String id, String userId) {
        Order order = order2Repository.findById(id).orElseThrow(()-> new ApiException(ErrorCode.ORDER_NOT_FOUND));
        if(!order.getUser().getId().equals(userId)){
            throw new ApiException(ErrorCode.ORDER_NOT_FOUND);
        }
        // Tells the app which lines can still be reviewed.
        return order2Mapper.toOrderDetailResponse(
                order, Map.of(), reviewRepository.findReviewedOrderItemIds(order.getId()));
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getStaffOrderDetail(String id) {
        Order order = order2Repository.findById(id).orElseThrow(()-> new ApiException(ErrorCode.ORDER_NOT_FOUND));

        Map<String, ItemStock> stockResult = checkStock(order);


        return order2Mapper.toOrderDetailResponse(order, stockResult);
    }

    private Map<String, ItemStock> checkStock(Order order) {
        String branchId = order.getBranch().getId();

        Map<String, BigDecimal> needed = new HashMap<>();             // ingredientId -> total for the order
        Map<String, String> names = new HashMap<>();                  // ingredientId -> name
        Map<String, Set<String>> ingredientsByItem = new HashMap<>(); // orderItemId -> ingredient ids it uses

        // 1. total needed per ingredient
        for (OrderItem oi : order.getOrderItems()) {
            Set<String> used = new HashSet<>();
            if (oi.getSizeId() != null) {
                for (ProductIngredient pi : productIngredientRepository.findByProductSize_Id(oi.getSizeId())) {
                    String ingredientId = pi.getIngredient().getId();
                    needed.merge(
                            ingredientId,
                            pi.getQuantity().multiply(BigDecimal.valueOf(oi.getQuantity())),
                            BigDecimal::add);
                    names.put(ingredientId, pi.getIngredient().getName());
                    used.add(ingredientId);
                }
            }
            ingredientsByItem.put(oi.getId(), used);
        }

        // 2. check each ingredient once, using the total
        Set<String> shortIds = new HashSet<>();
        needed.forEach((ingredientId, total) -> {
            if (!branchIngredientService.hasEnough(ingredientId, branchId, total)) {
                shortIds.add(ingredientId);
            }
        });

        // 3. per item: which of ITS ingredients are short
        Map<String, ItemStock> result = new HashMap<>();
        for (OrderItem oi : order.getOrderItems()) {
            List<String> missing = ingredientsByItem.get(oi.getId()).stream()
                    .filter(shortIds::contains)
                    .map(names::get)
                    .toList();
            result.put(oi.getId(), new ItemStock(missing.isEmpty(), missing));
        }
        return result;
    }

    @Transactional
    public OrderDetailResponse cancelOrder(String userId, String id) {
        paymentRepository.findByOrderIdForUpdate(id); // lock first, see PaymentRepository
        Order order = order2Repository.findById(id).orElseThrow(()-> new ApiException(ErrorCode.ORDER_NOT_FOUND));
        if(!order.getUser().getId().equals(userId)){
            throw new ApiException(ErrorCode.ORDER_NOT_FOUND);
        }
        if(order.getStatus() != OrderStatus.PENDING){
            throw new ApiException(ErrorCode.ORDER_CANNOT_BE_CANCELLED);
        }
        order.setStatus(OrderStatus.CANCELLED);

        // a deliberate cancel keeps the vouchers used; only money already paid is owed back
        Payment payment = order.getPayment();
        if (payment != null && payment.getPaymentMethod() == PaymentMethod.VN_PAY) {
            if (payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
                payment.setRefundStatus("REQUIRED");
            } else if (payment.getPaymentStatus() == PaymentStatus.PENDING) {
                payment.setPaymentStatus(PaymentStatus.CANCELLED);
            }
        } else if (payment != null && payment.getPaymentStatus() == PaymentStatus.PENDING) {
            payment.setPaymentStatus(PaymentStatus.CANCELLED); // COD: no cash will be collected
        }

        order2Repository.saveAndFlush(order);
        return order2Mapper.toOrderDetailResponse(order);
    }

    @Transactional
    public OrderDetailResponse updateStatus(String userId, String id, OrderStatus status) {
        paymentRepository.findByOrderIdForUpdate(id); // lock first, see PaymentRepository
        Order order = order2Repository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.ORDER_NOT_FOUND));

        OrderStatus oldStatus = order.getStatus();

        if (!oldStatus.canMoveTo(status)) {
            throw new ApiException(ErrorCode.ORDER_STATUS_CHANGE_NOT_ALLOWED);
        }

        Payment payment = order.getPayment();
        boolean vnPay = payment != null && payment.getPaymentMethod() == PaymentMethod.VN_PAY;
        boolean paid = vnPay && payment.getPaymentStatus() == PaymentStatus.COMPLETED;

        if (oldStatus == OrderStatus.PENDING && status == OrderStatus.PREPARING) {
            if (vnPay && !paid) {
                throw new ApiException(ErrorCode.ORDER_NOT_PAID);
            }
            deductIngredients(order);
        }

        order.setStatus(status);

        if (oldStatus == OrderStatus.PENDING && status == OrderStatus.REJECTED) {
            if (order.getUserOrderVoucher() != null) {
                order.getUserOrderVoucher().setStatus("UNUSED");
            }
            if (order.getUserDeliveryVoucher() != null) {
                order.getUserDeliveryVoucher().setStatus("UNUSED");
            }
            // a paid payment stays COMPLETED so the record of the money is kept
            if (payment != null && !paid) {
                payment.setPaymentStatus(PaymentStatus.CANCELLED);
            }
        }

        // rejected or undeliverable after paying: the money is refunded by hand
        if (paid && (status == OrderStatus.REJECTED || status == OrderStatus.DELIVERY_FAILED)) {
            payment.setRefundStatus("REQUIRED");
        }

        // cash is collected on delivery, so the order's outcome settles a COD payment
        if (payment != null && payment.getPaymentMethod() == PaymentMethod.COD) {
            if (status == OrderStatus.COMPLETED) {
                payment.setPaymentStatus(PaymentStatus.COMPLETED);
            } else if (status == OrderStatus.DELIVERY_FAILED) {
                payment.setPaymentStatus(PaymentStatus.CANCELLED);
            }
        }

        order2Repository.saveAndFlush(order);
        return order2Mapper.toOrderDetailResponse(order);
    }



    private void deductIngredients(Order order) {
        String branchId = order.getBranch().getId();
        Map<String, BigDecimal> needed = new TreeMap<>();

        for (OrderItem oi : order.getOrderItems()) {
            if (oi.getSizeId() == null) continue; // see the note below
            for (ProductIngredient pi : productIngredientRepository.findByProductSize_Id(oi.getSizeId())) {
                needed.merge(
                        pi.getIngredient().getId(),
                        pi.getQuantity().multiply(BigDecimal.valueOf(oi.getQuantity())),
                        BigDecimal::add);
            }
        }

        needed.forEach((ingredientId, amount) ->
                branchIngredientService.consumeIngredient(ingredientId, branchId, amount));
    }




    private Quote buildQuote(OrderPreviewRequest request, String userId) {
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
            } catch (RuntimeException e) {
                log.warn("Delivery fee calculation failed (branchId={}, lat={}, lng={})",
                        branch.getId(), request.latitude(), request.longitude(), e);
                errors.add(new PreviewErrorDto(null, "Cannot calculate delivery fee right now",
                        PreviewErrorCode.DELIVERY_FEE_UNAVAILABLE));
            }
        }


        VoucherCheck orderCheck = voucherService.checkEligibleVoucher( userId,
                request.userOrderVoucherId(), VoucherTarget.ORDER);
        VoucherCheck deliveryCheck =voucherService.checkEligibleVoucher(userId,
                request.userDeliveryVoucherId(), VoucherTarget.DELIVERY);

        // only vouchers that passed layer 1 go to pricing
        OrderVoucher orderVoucher = (orderCheck != null && orderCheck.reason() == null)
                ? orderCheck.userVoucher().getVoucher() : null;
        OrderVoucher deliveryVoucher = (deliveryCheck != null && deliveryCheck.reason() == null)
                ? deliveryCheck.userVoucher().getVoucher() : null;





//        List<PreviewVoucherDto> previewVoucher = new ArrayList<>();//TODO: a way to add userVoucher to the preview order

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

        OrderResult result = pricingService.calculate(new OrderInput(
                lineInputs,
                deliveryFee == null ? BigDecimal.ZERO : deliveryFee,
                km, orderVoucher, deliveryVoucher));

        VoucherRejectReason orderReject = orderCheck == null ? null
                : orderCheck.reason() != null ? orderCheck.reason() : result.orderReject();
        VoucherRejectReason deliveryReject = deliveryCheck == null ? null
                : deliveryCheck.reason() != null ? deliveryCheck.reason() : result.deliveryReject();





        PreviewVoucherDto orderVoucherPreview = toPreviewVoucher(request.userOrderVoucherId(), orderCheck, orderReject, result.orderDiscount());
        PreviewVoucherDto deliveryVoucherPreview = toPreviewVoucher(request.userDeliveryVoucherId(), deliveryCheck, deliveryReject, result.deliveryDiscount());



        boolean voucherRejected = orderReject != null || deliveryReject != null;

        boolean isReady = errors.isEmpty() && !itemLines.isEmpty()
                && !addressMissing && branch != null && deliveryFee != null
                && !voucherRejected;


        List<CartItemResponseDto> pricedItems = applyPricingToItems(itemLines, result.lines());

        // only keep a voucher in the Quote if it was actually applied
        UserOrderVoucher appliedOrder = (orderCheck != null && orderReject == null) ? orderCheck.userVoucher() : null;
        UserOrderVoucher appliedDelivery = (deliveryCheck != null && deliveryReject == null) ? deliveryCheck.userVoucher() : null;

        return new Quote(branch, pricedItems, result, deliveryFee, km,
                appliedOrder, appliedDelivery, errors,orderVoucherPreview, deliveryVoucherPreview, isReady);

    }


    private PreviewVoucherDto toPreviewVoucher(String userVoucherId, VoucherCheck check,
                                               VoucherRejectReason reject, BigDecimal discount) {
        if (check == null) return null;
        OrderVoucher voucher = check.userVoucher() == null ? null : check.userVoucher().getVoucher();
        return new PreviewVoucherDto(
                userVoucherId,
                voucher == null ? null : voucher.getName(),
                voucher == null ? null : voucher.getDescription(),
                voucher == null ? null : voucher.getDiscountType(),
                reject == null ? VoucherApplyStatus.APPLICABLE : VoucherApplyStatus.REJECTED,
                reject == null ? discount : BigDecimal.ZERO,
                reject,
                null
        );
    }



}


