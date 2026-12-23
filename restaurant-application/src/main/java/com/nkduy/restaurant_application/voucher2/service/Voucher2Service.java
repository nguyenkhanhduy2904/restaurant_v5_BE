package com.nkduy.restaurant_application.voucher2.service;


import com.nkduy.restaurant_application.mapper.Voucher2Mapper;
import com.nkduy.restaurant_application.order2.dto.VoucherCheck;
import com.nkduy.restaurant_application.order2.dto.VoucherRejectReason;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.repository.UserRepository;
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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class Voucher2Service {

    private final VoucherRepository voucherRepository;
    private final UserVoucherRepository userVoucherRepository;
    private final UserRepository userRepository;
    private final Voucher2Mapper voucher2Mapper;


    @Transactional
    public CreateVoucher2Response createVoucher(CreateVoucher2Request request) {
        if(request.startAt().isAfter(request.endAt())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date must be before end date");
        }
        if(request.startAt().isBefore(Instant.now())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date must be in the future");
        }

        if(request.endAt().isBefore(Instant.now())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must be in the future");
        }

        OrderVoucher orderVoucher = OrderVoucher.builder()

                .name(request.voucherName())
                .discountType(request.voucherType())
                .code(request.code())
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

    @Transactional
    public ClaimVoucherResponse claimVoucher(String userId, ClaimVoucherRequest request) {
        OrderVoucher voucher = voucherRepository.findByCode(request.code()).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Voucher not found"));


        User user = userRepository.findById(userId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if(userVoucherRepository.existsByUserIdAndVoucherId(userId, voucher.getId())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Voucher already claimed");
        }

        if(voucher.getEndAt().isBefore(Instant.now())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Voucher is already expired");
        }
        if(voucher.getStatus().equals("INACTIVE")){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Voucher is inactive");
        }
        if(voucher.getMaxClaim() !=null && voucher.getCurrentClaim()>=voucher.getMaxClaim()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Voucher claim limit reached");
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
