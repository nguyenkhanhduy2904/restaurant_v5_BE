package com.nkduy.restaurant_application.voucher2.controller;

import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.voucher2.dto.request.ClaimVoucherRequest;
import com.nkduy.restaurant_application.voucher2.dto.request.CreateVoucher2Request;
import com.nkduy.restaurant_application.voucher2.dto.response.ClaimVoucherResponse;
import com.nkduy.restaurant_application.voucher2.dto.response.CreateVoucher2Response;
import com.nkduy.restaurant_application.voucher2.service.Voucher2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/voucher2")
@RequiredArgsConstructor
public class Voucher2Controller {
    private final Voucher2Service voucher2Service;

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CreateVoucher2Response> createVoucher(@RequestBody CreateVoucher2Request request){
        return ApiResponse.ok(voucher2Service.createVoucher(request));
    }

    @PostMapping("/claim")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ClaimVoucherResponse> claimVoucher(@AuthenticationPrincipal String userId, @RequestBody ClaimVoucherRequest request){
        return ApiResponse.ok(voucher2Service.claimVoucher(userId, request));
    }

}
