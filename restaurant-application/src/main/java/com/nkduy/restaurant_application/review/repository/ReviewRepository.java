package com.nkduy.restaurant_application.review.repository;

import com.nkduy.restaurant_application.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, String> {
    Page<Review> findByOrderItem_Product_Id(String productId, Pageable pageable);
}
