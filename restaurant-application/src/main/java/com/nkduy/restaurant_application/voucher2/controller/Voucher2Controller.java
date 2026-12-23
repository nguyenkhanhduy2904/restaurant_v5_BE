package com.nkduy.restaurant_application.voucher2.controller;

import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.exception.ErrorCode;
import com.nkduy.restaurant_application.voucher2.dto.request.ClaimVoucherRequest;
import com.nkduy.restaurant_application.voucher2.dto.request.CreateVoucher2Request;
import com.nkduy.restaurant_application.voucher2.dto.response.ClaimVoucherResponse;
import com.nkduy.restaurant_application.voucher2.dto.response.CreateVoucher2Response;
import com.nkduy.restaurant_application.voucher2.dto.response.VoucherResponse;
import com.nkduy.restaurant_application.voucher2.service.Voucher2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/voucher2")
@RequiredArgsConstructor
public class Voucher2Controller {
    private final Voucher2Service voucher2Service;

    // Turns a failed role check into the right status code:
    //   401 = no valid token (missing, expired or invalid), 403 = signed in but not an admin.
    // The 401 matters because the app only refreshes its token when it gets a 401.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean signedIn = auth != null && !(auth instanceof AnonymousAuthenticationToken);
        HttpStatus status = signedIn ? HttpStatus.FORBIDDEN : HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(status)
                .body(ApiResponse.fail(signedIn ? ErrorCode.ACCESS_DENIED : ErrorCode.SIGN_IN_REQUIRED));
    }

    // Creates a voucher. Admin only.
    @PreAuthorize("hasRole('ADMIN')")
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
    @GetMapping("/my-vouchers")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Page<VoucherResponse>> getMyVouchers(
            @AuthenticationPrincipal String userId,
            @RequestParam(required = false, defaultValue = "UNUSED") String status,
            @PageableDefault(
                    size = 20,
                    sort = "claimedAt",
                    direction = Sort.Direction.DESC
            )Pageable pageable
            ){
        return ApiResponse.ok(voucher2Service.getMyVouchers(userId, status, pageable));

    }

    // Switches a voucher on or off, for example {"status": "INACTIVE"}. Admin only.
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{voucherId}/status")
    public ApiResponse<VoucherResponse> updateStatus(
            @PathVariable String voucherId,
            @RequestBody UpdateStatusRequest request
    ){
        return ApiResponse.ok(voucher2Service.updateStatus(voucherId, request.status()));
    }

    // Body of the request above. Status is the only field, so nothing else can be changed.
    public record UpdateStatusRequest(String status) {
    }

    // Lists all vouchers, including their codes. Admin only.
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/vouchers")
    public ApiResponse<Page<VoucherResponse>> getVouchers(
            @RequestParam(required = false) String status,
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )Pageable pageable
    ){
        return ApiResponse.ok(voucher2Service.getVouchers(status, pageable));

    }


}
