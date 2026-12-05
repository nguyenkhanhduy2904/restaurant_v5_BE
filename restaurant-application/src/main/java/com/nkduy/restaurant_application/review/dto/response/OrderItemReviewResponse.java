package com.nkduy.restaurant_application.review.dto.response;

import java.time.Instant;
import java.util.List;

public record OrderItemReviewResponse(
        String id,
        String orderItemId,
        String sizeName,
        List<String> optionsName,
        String userName,
        String userAvatarUrl,
        Integer rating,
        String comment,
        Instant createdAt,
        Instant updatedAt
) {
}
