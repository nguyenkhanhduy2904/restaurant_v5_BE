package com.nkduy.restaurant_application.voucher2.repository;

import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoucherRepository extends JpaRepository<OrderVoucher, String> {
    Optional<OrderVoucher> findByCode(String code);
    Page<OrderVoucher> findByStatus(String status, Pageable pageable);

}
