package com.nkduy.restaurant_application.voucher2.service;


import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.repository.UserRepository;
import com.nkduy.restaurant_application.voucher2.dto.request.ClaimVoucherRequest;
import com.nkduy.restaurant_application.voucher2.dto.request.CreateVoucher2Request;
import com.nkduy.restaurant_application.voucher2.dto.response.ClaimVoucherResponse;
import com.nkduy.restaurant_application.voucher2.dto.response.CreateVoucher2Response;
import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
import com.nkduy.restaurant_application.voucher2.entity.UserOrderVoucher;
import com.nkduy.restaurant_application.voucher2.repository.UserVoucherRepository;
import com.nkduy.restaurant_application.voucher2.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class Voucher2Service {

    private final VoucherRepository voucherRepository;
    private final UserVoucherRepository userVoucherRepository;
    private final UserRepository userRepository;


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

                .startAt(request.startAt())
                .endAt(request.endAt())
                .maxClaim(Long.valueOf(request.maxClaim()))

                .maxDiscount(BigDecimal.valueOf(request.maxDiscount()))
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

        return new ClaimVoucherResponse(
                saved.getVoucher().getName(),
                saved.getVoucher().getDiscountType(),
                saved.getVoucher().getStartAt(),
                saved.getVoucher().getEndAt(),
                saved.getStatus(),
                saved.getVoucher().getTarget()
        );
    }
}
