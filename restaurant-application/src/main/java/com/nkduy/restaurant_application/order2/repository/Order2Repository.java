package com.nkduy.restaurant_application.order2.repository;

import com.nkduy.restaurant_application.order2.entity.Order;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;

@Repository
public interface Order2Repository extends JpaRepository<Order, String> {
    Page<Order> findByUser_Id(String userId, Pageable pageable);

    Page<Order> findByUser_IdAndStatus(String userId, OrderStatus status, Pageable pageable);

    Page<Order> findByBranch_Id(String branchId, Pageable pageable);

    Page<Order> findByBranch_IdAndStatusIn(
            String branchId, Collection<OrderStatus> statuses, Pageable pageable);


    @Query("""
    SELECT COALESCE(SUM(o.finalPrice), 0)
    FROM Order o
    WHERE o.status = :status
      AND (:from IS NULL OR o.createdAt >= :from)
      AND (:to IS NULL OR o.createdAt < :to)
""")
    BigDecimal calculateTotalRevenue(
            @Param("status") OrderStatus status,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query("""
    SELECT COALESCE(SUM(oi.quantity), 0)
    FROM Order o
    JOIN o.orderItems oi
    WHERE o.status = :status
      AND (:from IS NULL OR o.createdAt >= :from)
      AND (:to IS NULL OR o.createdAt < :to)
""")
    Long calculateTotalProductsSold(
            @Param("status") OrderStatus status,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query("""
    SELECT COUNT(o)
    FROM Order o
    WHERE o.status = :status
      AND o.createdAt >= :from
      AND o.createdAt < :to
""")
    Long countOrdersByStatusAndDateRange(
            @Param("status") OrderStatus status,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    boolean existsByOrderItems_SizeIdAndStatus(String sizeId, OrderStatus status);
}
