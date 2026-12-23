package com.nkduy.restaurant_application.user.service;

import com.nkduy.restaurant_application.exception.ApiException;
import com.nkduy.restaurant_application.exception.ErrorCode;
import com.nkduy.restaurant_application.branch.entity.Branch;
import com.nkduy.restaurant_application.branch.repository.BranchRepository;
import com.nkduy.restaurant_application.user.dto.request.AddressRequest;
import com.nkduy.restaurant_application.user.entity.StaffBranch;
import com.nkduy.restaurant_application.image.entity.Upload;
import com.nkduy.restaurant_application.image.entity.UploadStatus;
import com.nkduy.restaurant_application.image.entity.UserAvatar;
import com.nkduy.restaurant_application.image.repository.UserAvatarRepository;
import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.image.service.UploadImageService;
import com.nkduy.restaurant_application.mapper.UserMapper;
import com.nkduy.restaurant_application.user.dto.StaffInfo;
import com.nkduy.restaurant_application.user.dto.request.AvatarChangeRequest;
import com.nkduy.restaurant_application.user.dto.request.UpdateProfileRequest;
import com.nkduy.restaurant_application.user.dto.response.AvatarChangeResponse;
import com.nkduy.restaurant_application.user.dto.response.UserInfoResponse;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.entity.UserAddress;
import com.nkduy.restaurant_application.user.repository.StaffBranchRepository;
import com.nkduy.restaurant_application.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UploadImageService uploadImageService;
    private final UserAvatarRepository userAvatarRepository;
    private final StorageUrlService storageUrlService;
    private final UserImageService userImageService;
    private final StaffBranchRepository staffBranchRepository;
    private final BranchRepository branchRepository;


    public UserInfoResponse getMe(String id) {
        User user = userRepository.findById(id).orElseThrow(()-> new ApiException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toUserInfoResponse(user);
    }

    @Transactional
    public UserInfoResponse editProfile(String id, UpdateProfileRequest request) {
        User user = userRepository.findById(id).orElseThrow(()-> new ApiException(ErrorCode.USER_NOT_FOUND));

        if (request.displayName()!=null && !request.displayName().isBlank()) {
            user.setDisplayName(request.displayName());
        }
        if(request.phone()!=null && !request.phone().isBlank()){
            user.setPhone(request.phone());
        }
        if (request.gender()!=null) {
            user.setGender(request.gender());
        }
        String avatarUrl = userImageService.getUserAvatarUrl(id);
        return userMapper.toUserInfoResponse(userRepository.save(user));
    }

    @Transactional
    public AvatarChangeResponse changeAvatar(String id, AvatarChangeRequest request) {
        User user = userRepository.findById(id).orElseThrow(()-> new ApiException(ErrorCode.USER_NOT_FOUND));
        List<Upload> upload = uploadImageService.getUploads(List.of(request.uploadId()));

        UserAvatar userAvatar = userAvatarRepository.findByUserId(user.getId()).orElse(UserAvatar.builder().user(user).build());
        userAvatar.setUrl(upload.getFirst().getObjectKey());

        UserAvatar saved = userAvatarRepository.save(userAvatar);

        // Change upload voucherStatus
        uploadImageService.changeUploadStatus(upload.getFirst(), UploadStatus.ATTACHED);

        return new AvatarChangeResponse(
                "Avatar changed successfully",
                storageUrlService.getPublicUrl(saved.getUrl())
        );

    }

    public Page<StaffInfo> getStaff(String status, String branchId, String name, Pageable pageable) {
        return staffBranchRepository
                .search(blankToNull(status), blankToNull(branchId), blankToNull(name), pageable)
                .map(userMapper::toStaffInfoResponse);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Transactional
    public StaffInfo updateStaff(String id, String status, String branchId) {
        boolean hasStatus = status != null && !status.isBlank();
        boolean hasBranch = branchId != null && !branchId.isBlank();

        if (!hasStatus && !hasBranch) {
            throw new ApiException(ErrorCode.NOTHING_TO_UPDATE);
        }
        if (hasStatus && !status.equals("ACTIVE") && !status.equals("INACTIVE")) {
            throw new ApiException(ErrorCode.INVALID_STATUS);
        }

        StaffBranch staffBranch = staffBranchRepository.findByStaffId(id)
                .orElseThrow(() -> new ApiException(ErrorCode.STAFF_NOT_FOUND));

        if (hasBranch && !branchId.equals(staffBranch.getBranch().getId())) {
            Branch branch = branchRepository.findById(branchId)
                    .orElseThrow(() -> new ApiException(ErrorCode.BRANCH_NOT_FOUND));
            staffBranch.setBranch(branch);
        }

        if (hasStatus) {
            staffBranch.setStatus(status);
            staffBranch.getStaff().setStatus(status);
        }

        return userMapper.toStaffInfoResponse(staffBranchRepository.save(staffBranch));
    }

    public StaffInfo getMeStaff(String id) {
        StaffBranch staffBranch = staffBranchRepository.findByStaffId(id)
                .orElseThrow(() -> new ApiException(ErrorCode.STAFF_NOT_FOUND));
        return userMapper.toStaffInfoResponse(staffBranch);

    }

    @Transactional
    public UserInfoResponse addAddress(String id, AddressRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));

        // First address automatically becomes default.
        boolean isMain = request.isDefault() != null
                ? request.isDefault()
                : user.getAddresses().isEmpty();

        // Only one default address is allowed.
        if (isMain) {
            user.getAddresses().forEach(address -> address.setIsMain(false));
        }

        UserAddress userAddress = UserAddress.builder()
                .name(request.name())
                .address(request.address())
                .longitude(request.longitude())
                .latitude(request.latitude())
                .isMain(isMain)
                .build();

        user.addAddress(userAddress);

        userRepository.flush();

        return userMapper.toUserInfoResponse(
                user

        );
    }

    @Transactional
    public UserInfoResponse removeAddress(String userId, String addressId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));

        UserAddress address = user.getAddresses().stream()
                .filter(a -> a.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.ADDRESS_NOT_FOUND));

        user.removeAddress(address);

        return userMapper.toUserInfoResponse(
                user

        );
    }

    @Transactional
    public UserInfoResponse setDefaultAddress(String id, String addressId) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));

        UserAddress target = user.getAddresses().stream()
                .filter(a -> a.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.ADDRESS_NOT_FOUND));

        // only one default allowed
        user.getAddresses().forEach(a -> a.setIsMain(false));
        target.setIsMain(true);

        return userMapper.toUserInfoResponse(
                user

        );
    }
}
