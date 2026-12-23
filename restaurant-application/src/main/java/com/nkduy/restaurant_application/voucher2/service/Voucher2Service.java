package com.nkduy.restaurant_application.voucher2.service;


import com.nkduy.restaurant_application.exception.ApiException;
import com.nkduy.restaurant_application.exception.ErrorCode;
import com.nkduy.restaurant_application.mapper.Voucher2Mapper;
import com.nkduy.restaurant_application.order2.dto.VoucherCheck;
import com.nkduy.restaurant_application.order2.dto.VoucherRejectReason;
import com.nkduy.restaurant_application.pricing.strategy.VoucherStrategyFactory;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.repository.UserRepository;
import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;
import com.nkduy.restaurant_application.voucher2.dto.request.ClaimVoucherRequest;
import com.nkduy.restaurant_application.voucher2.dto.request.CreateVoucher2Request;
import com.nkduy.restaurant_application.voucher2.dto.response.ClaimVoucherResponse;
import com.nkduy.restaurant_application.voucher2.dto.response.CreateVoucher2Response;
import com.nkduy.restaurant_application.voucher2.dto.response.VoucherResponse;
import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
import com.nkduy.restaurant_application.voucher2.entity.UserOrderVoucher;
import com.nkduy.restaurant_application.voucher2.entity.VoucherTarget;
import com.nkduy.restaurant_application.voucher2.repository.UserVoucherRepository;
import com.nkduy.restaurant_application.voucher2.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class Voucher2Service {

    // Longest name or code the database columns can hold.
    private static final int MAX_TEXT_LENGTH = 255;

    // The voucher types that can be priced, each with the only target it works with.
    // A type that is not listed here cannot be created.
    private static final Map<VoucherType, VoucherTarget> TARGET_BY_TYPE = Map.of(
            VoucherType.PERCENTAGE_OFF_ORDER, VoucherTarget.ORDER,
            VoucherType.DELIVERY_FLAT_DISCOUNT_UNDER_KM, VoucherTarget.DELIVERY
    );

    private final VoucherRepository voucherRepository;
    private final UserVoucherRepository userVoucherRepository;
    private final UserRepository userRepository;
    private final Voucher2Mapper voucher2Mapper;
    // Gives the pricing rule for a voucher type; used to check its parameters.
    private final VoucherStrategyFactory voucherStrategyFactory;
    // Converts the parameter map into the JSON form that the pricing rule reads.
    private final ObjectMapper objectMapper;


    @Transactional
    public CreateVoucher2Response createVoucher(CreateVoucher2Request request) {
        // Check the input first, so a bad request gets a clear 400 and nothing is saved.
        // Name and code are trimmed here, and the trimmed values are what get stored.
        String name = requireText(request.voucherName(), "voucherName", "Voucher name");
        String code = requireText(request.code(), "code", "Voucher code");
        if(request.maxClaim() == null || request.maxClaim() <= 0){
            throw new ApiException(ErrorCode.VALUE_MUST_BE_POSITIVE, Map.of("field", "maxClaim"),
                    "Max claim must be greater than 0");
        }
        validateTypeAndParams(request);
        if(request.startAt() == null || request.endAt() == null){
            throw new ApiException(ErrorCode.FIELD_REQUIRED,
                    Map.of("field", request.startAt() == null ? "startAt" : "endAt"),
                    "Start date and end date are required");
        }

        if(request.startAt().isAfter(request.endAt())){
            throw new ApiException(ErrorCode.INVALID_DATE_RANGE);
        }
        if(request.startAt().isBefore(Instant.now())){
            throw new ApiException(ErrorCode.DATE_IN_PAST, Map.of("field", "startAt"), "Start date must be in the future");
        }

        if(request.endAt().isBefore(Instant.now())){
            throw new ApiException(ErrorCode.DATE_IN_PAST, Map.of("field", "endAt"), "End date must be in the future");
        }
        // A code must be unique: answer 409 before the database rejects it with a vague error.
        if(voucherRepository.findByCode(code).isPresent()){
            throw new ApiException(ErrorCode.VOUCHER_CODE_ALREADY_EXISTS);
        }

        OrderVoucher orderVoucher = OrderVoucher.builder()

                .name(name)
                .discountType(request.voucherType())
                .code(code)
                .description(request.description())

                .startAt(request.startAt())
                .endAt(request.endAt())
                .maxClaim(Long.valueOf(request.maxClaim()))

                .maxDiscount(null)//TODO: max discount should be move inside params when the discount actually have a cap
                .target(request.voucherTarget())

                .rules(request.rules())
                .param(request.params())
                .build();

        OrderVoucher saved = voucherRepository.save(orderVoucher);

        return new CreateVoucher2Response(
                saved.getId(),
                saved.getCode(),
                saved.getName(),
                saved.getDescription(),
                saved.getDiscountType(),
                saved.getTarget(),
                saved.getStartAt(),
                saved.getEndAt(),
                saved.getStatus()

        );



    }

    // Returns the trimmed text, or rejects it when it is empty or too long.
    private String requireText(String value, String field, String label){
        String text = value == null ? "" : value.trim();
        if(text.isEmpty()){
            throw new ApiException(ErrorCode.FIELD_REQUIRED, Map.of("field", field), label + " is required");
        }
        if(text.length() > MAX_TEXT_LENGTH){
            throw new ApiException(ErrorCode.FIELD_TOO_LONG,
                    Map.of("field", field, "max", MAX_TEXT_LENGTH),
                    label + " must be at most " + MAX_TEXT_LENGTH + " characters");
        }
        return text;
    }

    /**
     * Checks the type, the target and the parameters when the voucher is created.
     * Without this, a broken voucher would only fail later, when a customer previews an order.
     */
    private void validateTypeAndParams(CreateVoucher2Request request){
        VoucherType type = request.voucherType();
        if(type == null || !TARGET_BY_TYPE.containsKey(type)){
            throw new ApiException(ErrorCode.UNSUPPORTED_VOUCHER_TYPE);
        }
        if(request.voucherTarget() != TARGET_BY_TYPE.get(type)){
            throw new ApiException(ErrorCode.VOUCHER_TARGET_MISMATCH);
        }
        if(request.params() == null){
            throw new ApiException(ErrorCode.INVALID_VOUCHER_PARAMS, Map.of(), "Voucher parameters are required");
        }
        // Let the pricing rule of this type check the values (for example percentage 1 to 100).
        try {
            voucherStrategyFactory.getStrategy(type)
                    .validate(objectMapper.valueToTree(request.params()));
        } catch (JacksonException e) {
            throw new ApiException(ErrorCode.INVALID_VOUCHER_PARAMS);
        } catch (IllegalArgumentException e) {
            throw new ApiException(ErrorCode.INVALID_VOUCHER_PARAMS, Map.of(), e.getMessage());
        }
    }


    // Switches a voucher on or off. Only the status is changed; all other fields stay as they are.
    // An INACTIVE voucher cannot be claimed or applied to an order.
    @Transactional
    public VoucherResponse updateStatus(String voucherId, String status){
        // Only these two values are allowed.
        if(!"ACTIVE".equals(status) && !"INACTIVE".equals(status)){
            throw new ApiException(ErrorCode.INVALID_STATUS, Map.of(), "Status must be ACTIVE or INACTIVE");
        }
        // Answer 404 when no voucher has this id.
        OrderVoucher voucher = voucherRepository.findById(voucherId)
                .orElseThrow(() -> new ApiException(ErrorCode.VOUCHER_NOT_FOUND));

        voucher.setStatus(status);
        OrderVoucher saved = voucherRepository.save(voucher);
        return voucher2Mapper.toVoucherResponse(saved);
    }

    @Transactional
    public ClaimVoucherResponse claimVoucher(String userId, ClaimVoucherRequest request) {
        OrderVoucher voucher = voucherRepository.findByCode(request.code()).orElseThrow(()-> new ApiException(ErrorCode.VOUCHER_NOT_FOUND));


        User user = userRepository.findById(userId).orElseThrow(()-> new ApiException(ErrorCode.USER_NOT_FOUND));

        if(userVoucherRepository.existsByUserIdAndVoucherId(userId, voucher.getId())){
            throw new ApiException(ErrorCode.VOUCHER_ALREADY_CLAIMED);
        }

        if(voucher.getEndAt().isBefore(Instant.now())){
            throw new ApiException(ErrorCode.VOUCHER_EXPIRED, Map.of(), "Voucher is already expired");
        }
        if(voucher.getStatus().equals("INACTIVE")){
            throw new ApiException(ErrorCode.VOUCHER_INACTIVE);
        }
        if(voucher.getMaxClaim() !=null && voucher.getCurrentClaim()>=voucher.getMaxClaim()){
            throw new ApiException(ErrorCode.VOUCHER_CLAIM_LIMIT_REACHED);
        }

        UserOrderVoucher userVoucher = UserOrderVoucher.builder()

                .voucher(voucher)
                .user(user)

                .build();
        UserOrderVoucher saved = userVoucherRepository.save(userVoucher);
        voucher.setCurrentClaim(voucher.getCurrentClaim()+1);

        return new ClaimVoucherResponse(
                saved.getVoucher().getName(),
                saved.getVoucher().getDiscountType(),
                saved.getVoucher().getStartAt(),
                saved.getVoucher().getEndAt(),
                saved.getStatus(),
                saved.getVoucher().getTarget()
        );
    }

    public VoucherCheck checkEligibleVoucher(String userId ,String userVoucherId, VoucherTarget target){
        if(userVoucherId == null || userVoucherId.isBlank()){
            return null;
        }
        UserOrderVoucher userVoucher = userVoucherRepository.findById(userVoucherId).orElse(null);
        if(userVoucher == null || !userVoucher.getUser().getId().equals(userId)){
            return new VoucherCheck(null, VoucherRejectReason.NOT_OWNED);
        }
        if(userVoucher.getStatus().equals("USED")){
            return new VoucherCheck(userVoucher, VoucherRejectReason.ALREADY_USED);
        }
        OrderVoucher voucher = userVoucher.getVoucher();
        if(voucher.getTarget() != target){
            return new VoucherCheck(userVoucher, VoucherRejectReason.WRONG_TARGET);
        }
        if(voucher.getStatus().equals("INACTIVE")){
            return new VoucherCheck(userVoucher, VoucherRejectReason.INACTIVE);
        }
        if(voucher.getEndAt().isBefore(Instant.now())){
            return new VoucherCheck(userVoucher, VoucherRejectReason.EXPIRED);
        }
        if(voucher.getStartAt().isAfter(Instant.now())){
            return new VoucherCheck(userVoucher, VoucherRejectReason.NOT_STARTED);
        }
        return new VoucherCheck(userVoucher, null);
    }


    public Page<VoucherResponse> getMyVouchers(String userId, String status, Pageable pageable) {
        Page<UserOrderVoucher> userOrderVouchers;
        if(status == null){
            userOrderVouchers = userVoucherRepository.findByUserId(userId, pageable);
        }
        else {
            userOrderVouchers = userVoucherRepository.findByUserIdAndStatus(userId, status, pageable);
        }
        return userOrderVouchers.map(userVoucher ->
                voucher2Mapper.toVoucherResponse(userVoucher.getVoucher(), userVoucher.getStatus(), userVoucher.getId())
        );
    }

    public void setUsed(UserOrderVoucher userVoucher){
        if(userVoucher == null){
            return;
        }


        userVoucher.setStatus("USED");
        userVoucherRepository.save(userVoucher);
    }


    public Page<VoucherResponse> getVouchers(String status, Pageable pageable) {
        Page<OrderVoucher> ls;
        if(status == null){
            ls = voucherRepository.findAll(pageable);
        }
        else{
            ls = voucherRepository.findByStatus(status, pageable);
        }
        return ls.map(voucher2Mapper::toVoucherResponse);


    }
}
