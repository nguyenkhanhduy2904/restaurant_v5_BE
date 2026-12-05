package com.nkduy.restaurant_application.review.dto.response;

import com.nkduy.restaurant_application.review.dto.request.OrderItemReviewRequest;

import java.util.List;

public record CreateReviewResponse(
        List<OrderItemReviewResponse> orderItemReviews
) {
}
