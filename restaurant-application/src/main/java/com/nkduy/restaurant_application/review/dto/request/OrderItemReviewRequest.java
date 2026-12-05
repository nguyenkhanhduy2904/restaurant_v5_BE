package com.nkduy.restaurant_application.review.dto.request;

public record OrderItemReviewRequest(
        Integer rating,
        String comment,
        String orderItemId
) {
}
