package com.nkduy.restaurant_application.order.repository;

import com.nkduy.restaurant_application.order2.entity.Payment;
import com.nkduy.restaurant_application.order2.dto.PaymentMethod;
import com.nkduy.restaurant_application.order2.dto.PaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String> {
    Optional<Payment> findByOrderId(String orderId);

    // Locked reads: callback, timeout job, cancel and staff updates take turns on the payment row.
    // Call these before anything else loads the payment, or the cached copy is returned.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.id = :id")
    Optional<Payment> findByIdForUpdate(@Param("id") String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.order.id = :orderId")
    Optional<Payment> findByOrderIdForUpdate(@Param("orderId") String orderId);

    @Query("select p.id from Payment p where p.paymentMethod = :method " +
            "and p.paymentStatus = :status and p.createdAt < :cutoff")
    List<String> findIds(@Param("method") PaymentMethod method,
                         @Param("status") PaymentStatus status,
                         @Param("cutoff") Instant cutoff);
}
