package com.nkduy.restaurant_application.review.controller;


import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.review.dto.request.CreateReviewRequest;
import com.nkduy.restaurant_application.review.dto.response.CreateReviewResponse;
import com.nkduy.restaurant_application.review.dto.response.OrderItemReviewResponse;
import com.nkduy.restaurant_application.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;


    @PostMapping()
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<CreateReviewResponse> postReview(@AuthenticationPrincipal String userId, @RequestBody CreateReviewRequest request){
        return ApiResponse.ok(reviewService.postReview(userId, request));

    }
    @GetMapping("/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Page<OrderItemReviewResponse>> getReviewsByProductId(
            @PathVariable String productId,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable){
        return ApiResponse.ok(reviewService.getReviewsByProduct(productId, pageable));
    }

}
