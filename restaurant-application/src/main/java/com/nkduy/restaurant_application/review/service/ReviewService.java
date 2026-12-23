package com.nkduy.restaurant_application.review.service;

import com.nkduy.restaurant_application.exception.ApiException;
import com.nkduy.restaurant_application.exception.ErrorCode;
import com.nkduy.restaurant_application.mapper.ReviewMapper;
import com.nkduy.restaurant_application.order.repository.OrderitemRepository;
import com.nkduy.restaurant_application.order2.entity.OrderItem;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;
import com.nkduy.restaurant_application.review.dto.request.CreateReviewRequest;
import com.nkduy.restaurant_application.review.dto.request.OrderItemReviewRequest;
import com.nkduy.restaurant_application.review.dto.response.CreateReviewResponse;
import com.nkduy.restaurant_application.review.dto.response.OrderItemReviewResponse;
import com.nkduy.restaurant_application.review.entity.Review;
import com.nkduy.restaurant_application.review.repository.ReviewRepository;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;
    private static final int MAX_COMMENT_LENGTH = 255; // size of review.comment

    private final ReviewRepository reviewRepository;
    private final OrderitemRepository orderitemRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;




    /**
     * Saves one review per order item.
     *
     * Rules:
     *  - the item belongs to the caller's order, and that order is COMPLETED
     *  - an order item can be reviewed only once. Ordering the same product again
     *    creates a new order item, so the customer can review it again.
     *
     * The database has no unique key on review.order_item_id, so this method is
     * the only thing enforcing "once". Anything else that saves reviews must do
     * the same checks.
     */
    @Transactional
    public CreateReviewResponse postReview(String userId, CreateReviewRequest request) {
        validate(request);

        List<String> orderItemIds = request.orderItemReviews().stream().map(OrderItemReviewRequest::orderItemId).toList();

        // Lock the items. This MUST stay the first query of the transaction: a plain
        // read before it would fix MySQL's snapshot (REPEATABLE READ), and a request
        // that waited for the lock would not see the review saved by the one before it.
        List<OrderItem> orderItems = orderitemRepository.findAllByIdForUpdate(orderItemIds);

        Map<String, OrderItem> orderItemMap = orderItems.stream().collect(Collectors.toMap(OrderItem::getId, orderItem -> orderItem));

        if(orderItems.size() != orderItemIds.size()){
            throw new ApiException(ErrorCode.ORDER_ITEM_NOT_FOUND);
        }

        User user = userRepository.findById(userId).orElseThrow(()-> new ApiException(ErrorCode.USER_NOT_FOUND));


        if(!orderItems.stream().allMatch(orderItem -> orderItem.getOrder().getUser().equals(user))){
            throw new ApiException(ErrorCode.ORDER_ITEM_NOT_FOUND);
        }

        // Only food that was actually delivered can be reviewed.
        if(orderItems.stream().anyMatch(orderItem -> orderItem.getOrder().getStatus() != OrderStatus.COMPLETED)){
            throw new ApiException(ErrorCode.REVIEW_ORDER_NOT_COMPLETED);
        }

        // Safe to check here: we hold the lock, so no one else can add a review
        // for these items until this transaction commits.
        if(reviewRepository.existsByOrderItem_IdIn(orderItemIds)){
            throw new ApiException(ErrorCode.REVIEW_ALREADY_POSTED);
        }



        List<Review> ls = new ArrayList<>();
        for (OrderItemReviewRequest i : request.orderItemReviews()) {
            Review review = Review.builder()
                    .user(user)
                    .orderItem(orderItemMap.get(i.orderItemId()))
                    .rating(Long.valueOf(i.rating()))
                    .comment(i.comment())
                    .build();
            ls.add(review);
        }
        List<Review> savedReviews = reviewRepository.saveAll(ls);

        return new CreateReviewResponse(
                savedReviews.stream().map(reviewMapper::toOrderItemReviewResponse).toList()
        );
    }

    /** Rejects bad input with 400 before touching the database. */
    private void validate(CreateReviewRequest request) {
        List<OrderItemReviewRequest> reviews = request.orderItemReviews();
        if (reviews == null || reviews.isEmpty()) {
            throw new ApiException(ErrorCode.REVIEW_EMPTY);
        }

        Set<String> seenItemIds = new HashSet<>();
        for (OrderItemReviewRequest review : reviews) {
            if (review == null || review.orderItemId() == null) {
                throw new ApiException(ErrorCode.FIELD_REQUIRED, Map.of("field", "orderItemId"));
            }
            // The same item twice in one request would save two reviews for it.
            if (!seenItemIds.add(review.orderItemId())) {
                throw new ApiException(ErrorCode.REVIEW_DUPLICATE_ITEM);
            }
            if (review.rating() == null || review.rating() < MIN_RATING || review.rating() > MAX_RATING) {
                throw new ApiException(ErrorCode.REVIEW_RATING_OUT_OF_RANGE,
                        Map.of("min", MIN_RATING, "max", MAX_RATING));
            }
            if (review.comment() != null && review.comment().length() > MAX_COMMENT_LENGTH) {
                throw new ApiException(ErrorCode.FIELD_TOO_LONG,
                        Map.of("field", "comment", "max", MAX_COMMENT_LENGTH));
            }
        }
    }

    public Page<OrderItemReviewResponse> getReviewsByProduct(String productId, Pageable pageable) {
        Page<Review> ls = reviewRepository.findByOrderItem_Product_Id(productId, pageable);
        return ls.map(reviewMapper::toOrderItemReviewResponse);
    }
}
