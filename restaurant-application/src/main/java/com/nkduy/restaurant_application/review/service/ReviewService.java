package com.nkduy.restaurant_application.review.service;

import com.nkduy.restaurant_application.mapper.ReviewMapper;
import com.nkduy.restaurant_application.order.repository.OrderitemRepository;
import com.nkduy.restaurant_application.order2.entity.OrderItem;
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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final OrderitemRepository orderitemRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;




    @Transactional
    public CreateReviewResponse postReview(String userId, CreateReviewRequest request) {
        List<String> orderItemIds = request.orderItemReviews().stream().map(OrderItemReviewRequest::orderItemId).toList();
        List<OrderItem> orderItems = orderitemRepository.findAllById(orderItemIds);

        Map<String, OrderItem> orderItemMap = orderItems.stream().collect(Collectors.toMap(OrderItem::getId, orderItem -> orderItem));

        if(orderItems.size() != orderItemIds.size()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more order items not found");
        }

        User user = userRepository.findById(userId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));


        if(!orderItems.stream().allMatch(orderItem -> orderItem.getOrder().getUser().equals(user))){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more order items not found(actually one of them is not yours, delete this part after testing)");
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

    public Page<OrderItemReviewResponse> getReviewsByProduct(String productId, Pageable pageable) {
        Page<Review> ls = reviewRepository.findByOrderItem_Product_Id(productId, pageable);
        return ls.map(reviewMapper::toOrderItemReviewResponse);
    }
}
