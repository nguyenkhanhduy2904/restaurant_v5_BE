package com.nkduy.restaurant_application.auth.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.auth.dto.request.*;
import com.nkduy.restaurant_application.auth.dto.response.AuthResponse;
import com.nkduy.restaurant_application.auth.dto.response.VerifyRequest;
import com.nkduy.restaurant_application.auth.service.AuthService;
import com.nkduy.restaurant_application.user.dto.response.UserInfoResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register-admin")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponse> registerAdmin(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.registerAdmin(request));
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request){
        return ApiResponse.ok(authService.login(request));
    }
    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request){
        return ApiResponse.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Void> logout(@Valid @RequestBody RefreshTokenRequest request){
        return ApiResponse.ok(authService.logOut(request));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{branchId}/register-staff")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserInfoResponse> registerStaff(@RequestBody RegisterRequest request, @PathVariable String branchId ){
        return  ApiResponse.ok(authService.registerStaff(branchId, request));
    }

    @GetMapping("/verify-email")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<String> requestEmailVerification(
            @AuthenticationPrincipal String id
    ) {
        return ApiResponse.ok(authService.requestEmailVerification(id));
    }

    @PostMapping("/verify-email")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserInfoResponse> confirmEmailVerification(
            @AuthenticationPrincipal String id,
            @RequestBody VerifyRequest request
    ) {
        return ApiResponse.ok(
                authService.confirmEmailVerification(id, request.otp())
        );
    }

    @PostMapping("/change-pass")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<String> changePassword(@AuthenticationPrincipal String id, @RequestBody ChangePassRequest request){
        return ApiResponse.ok(authService.changePass(id, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/mail/test")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<String> testEmailService(@RequestParam String email ,@RequestParam String subject, @RequestParam String content){
        return ApiResponse.ok(authService.testEmail(email,subject, content));
    }

    @GetMapping("/forgot-password")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<String> requestForgotPassword(@RequestParam String email){
        return ApiResponse.ok(authService.requestForgotPassword(email));
    }

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<String> confirmForgotPassword(@RequestBody VerifyForgotPassRequest request){
        return ApiResponse.ok(authService.confirmForgotPassword(request));

    }







}
