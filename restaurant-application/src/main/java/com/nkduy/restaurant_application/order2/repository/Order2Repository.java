package com.nkduy.restaurant_application.order2.repository;

import com.nkduy.restaurant_application.order2.entity.Order;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface Order2Repository extends JpaRepository<Order, String> {
    Page<Order> findByUser_Id(String userId, Pageable pageable);

    Page<Order> findByUser_IdAndStatus(String userId, OrderStatus status, Pageable pageable);
}
