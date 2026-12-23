package com.nkduy.restaurant_application.voucher.service;

import com.nkduy.restaurant_application.exception.ApiException;
import com.nkduy.restaurant_application.exception.ErrorCode;
import com.nkduy.restaurant_application.mapper.VoucherMapper;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.repository.UserRepository;
import com.nkduy.restaurant_application.voucher.dto.request.CreateUserOrderVoucherRequest;
import com.nkduy.restaurant_application.voucher.dto.response.CreateUserOrderVoucherResponse;
import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
import com.nkduy.restaurant_application.voucher2.entity.UserOrderVoucher;
import com.nkduy.restaurant_application.voucher.repository.OrderVoucherRepository;
import com.nkduy.restaurant_application.voucher.repository.UserOrderVoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class UserOrderVoucherService {
    private final OrderVoucherRepository orderVoucherRepository;
    private final VoucherMapper voucherMapper;
    private final UserOrderVoucherRepository userOrderVoucherRepository;
    private final UserRepository userRepository;

    @Transactional
    public CreateUserOrderVoucherResponse claimVoucher(CreateUserOrderVoucherRequest request, String userId) {
        OrderVoucher voucher = orderVoucherRepository.findByCode(request.code())
                .orElseThrow(() -> new ApiException(ErrorCode.VOUCHER_NOT_FOUND));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));

        if (!"ACTIVE".equalsIgnoreCase(voucher.getStatus())) {

            throw new ApiException(ErrorCode.VOUCHER_INACTIVE);
        }

        Instant now = Instant.now();

        if (voucher.getEndAt() != null && now.isAfter(voucher.getEndAt())) {
            throw new ApiException(ErrorCode.VOUCHER_EXPIRED);
        }

        if (voucher.getMaxClaim() != null && voucher.getCurrentClaim() != null && voucher.getCurrentClaim() >= voucher.getMaxClaim()) {
            throw new ApiException(ErrorCode.VOUCHER_CLAIM_LIMIT_REACHED);
        }

        if (userOrderVoucherRepository.existsByUserIdAndVoucherId(user.getId(), voucher.getId())) {
            throw new ApiException(ErrorCode.VOUCHER_ALREADY_CLAIMED);
        }

        voucher.setCurrentClaim(voucher.getCurrentClaim() != null ? voucher.getCurrentClaim() + 1 : 1L);
        orderVoucherRepository.save(voucher);

        UserOrderVoucher userVoucher = UserOrderVoucher.builder()
                .voucher(voucher)
                .user(user)
                .build();

        return new CreateUserOrderVoucherResponse(userOrderVoucherRepository.save(userVoucher));
    }


    public UserOrderVoucher getUsableVoucher(String orderVoucherId, String userId){
        UserOrderVoucher userVoucher = userOrderVoucherRepository.findByUserIdAndVoucherId(userId, orderVoucherId);
        if(userVoucher == null){
            return null;
        }
        return userVoucher;
    }

    public void markUse(UserOrderVoucher userOrderVoucher) {
        //TODO: implement
    }
}
