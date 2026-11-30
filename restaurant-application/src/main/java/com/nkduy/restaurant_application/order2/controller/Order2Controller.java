package com.nkduy.restaurant_application.order2.controller;

import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.order.dto.request.PreviewOrderRequest;
import com.nkduy.restaurant_application.order2.dto.request.OrderPreviewRequest;
import com.nkduy.restaurant_application.order2.dto.response.OrderPreviewResponse;
import com.nkduy.restaurant_application.order2.service.Order2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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





}
