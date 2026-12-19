package com.nkduy.restaurant_application.user.dto;

import com.nkduy.restaurant_application.branch.dto.response.BranchInfoResponse;
import com.nkduy.restaurant_application.user.dto.response.UserInfoResponse;

public record StaffInfo(
        UserInfoResponse info,
        BranchInfoResponse branch
) {
}
