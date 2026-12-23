package com.nkduy.restaurant_application.review.repository;

import com.nkduy.restaurant_application.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Set;

public interface ReviewRepository extends JpaRepository<Review, String> {
    Page<Review> findByOrderItem_Product_Id(String productId, Pageable pageable);

    /** True if at least one of these order items already has a review. */
    boolean existsByOrderItem_IdIn(Collection<String> orderItemIds);

    /** Ids of the items in one order that already have a review. */
    @Query("select r.orderItem.id from Review r where r.orderItem.order.id = :orderId")
    Set<String> findReviewedOrderItemIds(@Param("orderId") String orderId);
}
