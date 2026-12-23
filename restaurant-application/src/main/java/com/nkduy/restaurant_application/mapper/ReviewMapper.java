package com.nkduy.restaurant_application.mapper;

import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.review.dto.response.OrderItemReviewResponse;
import com.nkduy.restaurant_application.review.entity.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReviewMapper {
    private final StorageUrlService storageUrlService;

    public OrderItemReviewResponse toOrderItemReviewResponse (Review review){
        return new OrderItemReviewResponse(
                review.getId(),
                review.getOrderItem().getId(),
                review.getOrderItem().getSizeName(),
                review.getOrderItem().getOptionNames(),
                review.getUser().getDisplayName(),
                // Not every user has uploaded an avatar; the app shows a placeholder for null.
                review.getUser().getAvatar() == null
                        ? null
                        : storageUrlService.getPublicUrl(review.getUser().getAvatar().getUrl()),
                Math.toIntExact(review.getRating()),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
