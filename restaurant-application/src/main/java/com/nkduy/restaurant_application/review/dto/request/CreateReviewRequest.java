package com.nkduy.restaurant_application.review.dto.request;

import java.util.List;

public record CreateReviewRequest(
        List<OrderItemReviewRequest> orderItemReviews
) {
}
