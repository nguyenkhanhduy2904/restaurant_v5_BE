package com.nkduy.restaurant_application.user.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.user.dto.StaffInfo;
import com.nkduy.restaurant_application.user.dto.request.AddressRequest;
import com.nkduy.restaurant_application.user.dto.request.AvatarChangeRequest;
import com.nkduy.restaurant_application.user.dto.request.UpdateProfileRequest;
import com.nkduy.restaurant_application.user.dto.response.AvatarChangeResponse;
import com.nkduy.restaurant_application.user.dto.response.UserInfoResponse;
import com.nkduy.restaurant_application.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserInfoResponse> getMe(@AuthenticationPrincipal String id){
        return ApiResponse.ok(userService.getMe(id));
    }


    @PatchMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserInfoResponse> editProfile(@AuthenticationPrincipal String id,@Valid @RequestBody UpdateProfileRequest request){
        return ApiResponse.ok(userService.editProfile(id, request));
    }


    @PatchMapping("/change-avatar")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<AvatarChangeResponse> changeAvatar(@AuthenticationPrincipal String id, @Valid @RequestBody AvatarChangeRequest request){
        return ApiResponse.ok(userService.changeAvatar(id, request));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/staff")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Page<StaffInfo>> getStaff(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) String name,
            @PageableDefault(
                    size = 20

            )Pageable pageable
            ){
        return ApiResponse.ok(userService.getStaff(status, branchId, name,  pageable));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/staff/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<StaffInfo> updateStaff(
            @PathVariable String id,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String branchId) {
        return ApiResponse.ok(userService.updateStaff(id, status, branchId));
    }

    @GetMapping("/staff/me")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<StaffInfo> getMyStaffBranch(@AuthenticationPrincipal String id){
        return ApiResponse.ok(userService.getMeStaff(id));
    }

    @PostMapping("/add-address")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserInfoResponse> addAddress(@AuthenticationPrincipal String id, @RequestBody AddressRequest request){
        return ApiResponse.ok(userService.addAddress(id, request));

    }
    @PatchMapping("/{addressId}/remove-address")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserInfoResponse> removeAddress(@AuthenticationPrincipal String id, @PathVariable String addressId){
        return ApiResponse.ok(userService.removeAddress(id, addressId));
    }

    @PatchMapping("/{addressId}/set-default")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserInfoResponse> setDefaultAddress(
            @AuthenticationPrincipal String id, @PathVariable String addressId) {
        return ApiResponse.ok(userService.setDefaultAddress(id, addressId));
    }







}
