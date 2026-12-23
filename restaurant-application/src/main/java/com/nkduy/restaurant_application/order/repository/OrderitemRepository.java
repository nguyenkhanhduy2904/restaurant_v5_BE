package com.nkduy.restaurant_application.order.repository;

import com.nkduy.restaurant_application.order2.entity.OrderItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface OrderitemRepository extends JpaRepository<OrderItem, String> {
    List<OrderItem> findByOrderId(String orderId);
    List<OrderItem> findByOrder_IdIn(Collection<String> orderIds);

    /**
     * Loads order items and locks their rows (SELECT ... FOR UPDATE) until the
     * current transaction ends. Used when posting reviews, so that two requests
     * for the same item run one after the other instead of side by side.
     * "order by" makes every request lock rows in the same order, which avoids deadlocks.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from OrderItem i where i.id in :ids order by i.id")
    List<OrderItem> findAllByIdForUpdate(@Param("ids") Collection<String> ids);
}
