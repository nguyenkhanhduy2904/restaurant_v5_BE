package com.nkduy.restaurant_application.voucher2.repository;

import com.nkduy.restaurant_application.voucher2.entity.UserOrderVoucher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserVoucherRepository extends JpaRepository<UserOrderVoucher, String> {
}
