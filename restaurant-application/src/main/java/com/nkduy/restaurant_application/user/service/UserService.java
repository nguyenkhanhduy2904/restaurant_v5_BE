package com.nkduy.restaurant_application.user.service;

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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        User user = userRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return userMapper.toUserInfoResponse(user, storageUrlService.getPublicUrl(userImageService.getUserAvatarUrl(user.getId())));
    }

    @Transactional
    public UserInfoResponse editProfile(String id, UpdateProfileRequest request) {
        User user = userRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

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
        return userMapper.toUserInfoResponse(userRepository.save(user), storageUrlService.getPublicUrl(userImageService.getUserAvatarUrl(user.getId())));
    }

    @Transactional
    public AvatarChangeResponse changeAvatar(String id, AvatarChangeRequest request) {
        User user = userRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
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

    public Page<StaffInfo> getStaff(String status, Pageable pageable) {

        Page<StaffBranch> ls;

        if(status == null){
            ls = staffBranchRepository.findAll(pageable);
        }
        else{
            ls = staffBranchRepository.findByStatus(status, pageable);
        }
        return ls.map(userMapper::toStaffInfoResponse);
    }

    @Transactional
    public StaffInfo updateStaff(String id, String status, String branchId) {
        boolean hasStatus = status != null && !status.isBlank();
        boolean hasBranch = branchId != null && !branchId.isBlank();

        if (!hasStatus && !hasBranch) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nothing to update");
        }
        if (hasStatus && !status.equals("ACTIVE") && !status.equals("INACTIVE")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        }

        StaffBranch staffBranch = staffBranchRepository.findByStaffId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Staff not found"));

        if (hasBranch && !branchId.equals(staffBranch.getBranch().getId())) {
            Branch branch = branchRepository.findById(branchId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Branch not found"));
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
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Staff not found"));
        return userMapper.toStaffInfoResponse(staffBranch);

    }

    @Transactional
    public UserInfoResponse addAddress(String id, AddressRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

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
                user,
                storageUrlService.getPublicUrl(
                        userImageService.getUserAvatarUrl(user.getId())
                )
        );
    }

    @Transactional
    public UserInfoResponse removeAddress(String userId, String addressId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        UserAddress address = user.getAddresses().stream()
                .filter(a -> a.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Address not found"
                ));

        user.removeAddress(address);

        return userMapper.toUserInfoResponse(
                user,
                storageUrlService.getPublicUrl(
                        userImageService.getUserAvatarUrl(user.getId())
                )
        );
    }

    @Transactional
    public UserInfoResponse setDefaultAddress(String id, String addressId) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        UserAddress target = user.getAddresses().stream()
                .filter(a -> a.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Address not found"));

        // only one default allowed
        user.getAddresses().forEach(a -> a.setIsMain(false));
        target.setIsMain(true);

        return userMapper.toUserInfoResponse(
                user,
                storageUrlService.getPublicUrl(
                        userImageService.getUserAvatarUrl(user.getId())
                )
        );
    }
}
