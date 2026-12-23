package com.nkduy.restaurant_application.mapper;


import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.user.dto.StaffInfo;
import com.nkduy.restaurant_application.user.dto.response.AddressResponse;
import com.nkduy.restaurant_application.user.dto.response.UserInfoResponse;
import com.nkduy.restaurant_application.user.entity.StaffBranch;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.entity.UserAddress;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
@RequiredArgsConstructor
@Component
public class UserMapper {
    private final BranchMapper branchMapper;
    private final StorageUrlService storageUrlService;
//    public UserInfoResponse toUserInfoResponse(User user, String avatarUrl) {
//        return new UserInfoResponse(
//                user.getId()
//                , user.getDisplayName()
//                , user.getRole()
//                , user.getStatus()
//                , user.getPhone()
//                , user.getGender()
//
//        , avatarUrl,
//                user.getAddresses().stream().map(this::toAddressResponse).toList());
//
//    }

    public UserInfoResponse toUserInfoResponse(User user) {
        String avatarUrl = user.getAvatar() != null
                ? user.getAvatar().getUrl()
                : null;

        Boolean isVerify = user.getLocalCredential() != null
                ? user.getLocalCredential().getIsVerify()
                : null;

        return new UserInfoResponse(
                user.getId(),
                user.getDisplayName(),
                user.getRole(),
                user.getStatus(),
                user.getPhone(),
                user.getGender(),
                storageUrlService.getPublicUrl(avatarUrl),
                user.getAddresses().stream()
                        .map(this::toAddressResponse)
                        .toList(),
                isVerify
        );
    }

    public AddressResponse toAddressResponse(UserAddress userAddress){
        return new AddressResponse(
                userAddress.getId(),
                userAddress.getName(),
                userAddress.getAddress(),
                userAddress.getIsMain(),
                userAddress.getLongitude(),
                userAddress.getLatitude()

        );
    }

    public StaffInfo toStaffInfoResponse(StaffBranch staffBranch){
        User user = staffBranch.getStaff();
//        String avatarUrl = null;
//
//        if(user.getAvatar() != null){
//            avatarUrl = storageUrlService.getPublicUrl(user.getAvatar().getUrl());
//        }
        
        return new StaffInfo(
                toUserInfoResponse(user),
                branchMapper.toBranchInfoResponse(staffBranch.getBranch())
        );
    }
}
