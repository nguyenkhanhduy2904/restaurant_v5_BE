package com.nkduy.restaurant_application.order2.controller;

import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.order.dto.request.PreviewOrderRequest;
import com.nkduy.restaurant_application.order2.dto.request.OrderCreateRequest;
import com.nkduy.restaurant_application.order2.dto.request.OrderPreviewRequest;
import com.nkduy.restaurant_application.order2.dto.response.OrderCreateResponse;
import com.nkduy.restaurant_application.order2.dto.response.OrderDetailResponse;
import com.nkduy.restaurant_application.order2.dto.response.OrderPreviewResponse;
import com.nkduy.restaurant_application.order2.dto.response.OrderSummaryResponse;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;
import com.nkduy.restaurant_application.order2.service.Order2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/order2")
@RequiredArgsConstructor
public class Order2Controller {
    private final Order2Service order2Service;

    @PostMapping("/preview")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<OrderPreviewResponse> previewOrder(@RequestBody OrderPreviewRequest request){
        return ApiResponse.ok(order2Service.previewOrder(request));
    }

    @PostMapping("/create-order")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderCreateResponse> createOrder(@AuthenticationPrincipal String id, @RequestBody OrderCreateRequest request){
        return ApiResponse.ok(order2Service.createOrder(id,request));
    }

    @GetMapping("/orders")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Page<OrderSummaryResponse>> getOrders(
            @AuthenticationPrincipal String id,
            @RequestParam(required = false)OrderStatus status,
            @PageableDefault(
                    sort = "createdAt",
                    size = 20,
                    direction = Sort.Direction.DESC

            ) Pageable pageable
            ){
        return ApiResponse.ok(order2Service.getOrders(id, status, pageable));

    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<OrderDetailResponse> getOrderDetail(@PathVariable String id, @AuthenticationPrincipal String userId){
        return ApiResponse.ok(order2Service.getOrderDetail(id, userId));
    }

    @GetMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<OrderDetailResponse> cancelOrder(@AuthenticationPrincipal String userId, @PathVariable String id){
        return ApiResponse.ok(order2Service.cancelOrder(userId, id));
    }

    @PatchMapping("/{id}/status/{status}")
    @ResponseStatus(HttpStatus.OK)
    public  ApiResponse<OrderDetailResponse> updateStatus(@AuthenticationPrincipal String userId, @PathVariable String id, @PathVariable OrderStatus status){
        return ApiResponse.ok(order2Service.updateStatus(userId, id, status));
    }


    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @PatchMapping("/{id}/reject")
    @ResponseStatus(HttpStatus.OK)

    public ApiResponse<OrderDetailResponse> rejectOrder( @PathVariable String id){
        return ApiResponse.ok(order2Service.rejectOrder( id));
    }



}
