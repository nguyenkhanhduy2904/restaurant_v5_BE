package com.nkduy.restaurant_application.order2.service;

import com.nkduy.restaurant_application.branch.entity.Branch;
import com.nkduy.restaurant_application.branch.entity.BranchStatus;
import com.nkduy.restaurant_application.branch.repository.BranchRepository;
import com.nkduy.restaurant_application.exception.OutOfRangeDeliveryException;
import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.mapper.BranchMapper;
import com.nkduy.restaurant_application.order2.dto.*;
import com.nkduy.restaurant_application.order2.dto.request.OrderPreviewRequest;
import com.nkduy.restaurant_application.order2.dto.response.OrderPreviewResponse;
import com.nkduy.restaurant_application.product.entity.*;
import com.nkduy.restaurant_application.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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


    @Transactional(readOnly = true)
    public OrderPreviewResponse previewOrder(OrderPreviewRequest request) {
        List<PreviewErrorDto> errors = new ArrayList<>();
        Branch branch = null;
        boolean addressMissing = request.latitude() == null || request.longitude() == null;

        if (request.branchId() != null && !request.branchId().isBlank()) {
            branch = branchRepository.findById(request.branchId()).orElse(null);
            if (branch == null) {
                errors.add(new PreviewErrorDto(null, "Branch not found", PreviewErrorCode.BRANCH_NOT_FOUND));
            } else if (branch.getStatus() == BranchStatus.INACTIVE) {
                errors.add(new PreviewErrorDto(null, "Branch unavailable", PreviewErrorCode.BRANCH_CLOSED));
                branch = null;                      // don't show or price with an unusable branch
            }
        } else if (!addressMissing) {
            // TODO: branch = findNearestAvailableBranch(request.latitude(), request.longitude());
            // if (branch == null) add OUT_OF_DELIVERY_RANGE error
        }

        List<CartItemResponseDto> itemLines = priceItems(request.items(), errors);

        BigDecimal subTotal = itemLines.stream()
                .filter(CartItemResponseDto::valid)
                .map(CartItemResponseDto::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal deliveryFee = null;

        if (branch != null && !addressMissing) {
            try {
                double km = delivery2Service.distanceKm(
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

        List<PreviewVoucherDto> previewVoucher = new ArrayList<>();

        BigDecimal totalDiscount = previewVoucher.stream()
                .filter(v -> v.status() == VoucherApplyStatus.APPLIED)
                .map(PreviewVoucherDto::totalDiscountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);



        BigDecimal fee = deliveryFee == null ? BigDecimal.ZERO : deliveryFee;
        BigDecimal totalPrice = subTotal.add(fee).subtract(totalDiscount).max(BigDecimal.ZERO);


        boolean isReady = errors.isEmpty() && !itemLines.isEmpty()
                && !addressMissing && branch != null && deliveryFee != null;



        return new OrderPreviewResponse(
                branch == null ? null : branchMapper.toBranchInfoResponse(branch),
                itemLines,
                subTotal,
                deliveryFee,
                totalPrice,
                previewVoucher,
                errors,
                isReady
        );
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

        BigDecimal finalUnitPrice = product.getUnitPrice().add(additionPrice);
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
}
