package com.nkduy.restaurant_application.voucher2.repository;

import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
import com.nkduy.restaurant_application.voucher2.entity.UserOrderVoucher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserVoucherRepository extends JpaRepository<UserOrderVoucher, String> {
    Page<UserOrderVoucher> findByUserId(String userId, Pageable pageable);
    Page<UserOrderVoucher> findByUserIdAndStatus(String userId, String status, Pageable pageable);
    boolean existsByUserIdAndVoucherId(String userId, String voucherId);
}
