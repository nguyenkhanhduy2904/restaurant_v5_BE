package com.nkduy.restaurant_application.auth.service;

import com.nkduy.restaurant_application.auth.dto.request.*;
import com.nkduy.restaurant_application.auth.dto.response.AuthResponse;
import com.nkduy.restaurant_application.auth.entity.LocalCredential;
import com.nkduy.restaurant_application.auth.repository.LocalCredentialRepository;
import com.nkduy.restaurant_application.branch.entity.Branch;
import com.nkduy.restaurant_application.config.util.OtpUtils;
import com.nkduy.restaurant_application.email.EmailService;
import com.nkduy.restaurant_application.user.entity.Otp;
import com.nkduy.restaurant_application.user.entity.StaffBranch;
import com.nkduy.restaurant_application.branch.repository.BranchRepository;
import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.mapper.UserMapper;
import com.nkduy.restaurant_application.user.dto.response.UserInfoResponse;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.repository.OtpRepository;
import com.nkduy.restaurant_application.user.repository.StaffBranchRepository;
import com.nkduy.restaurant_application.user.repository.UserRepository;
import com.nkduy.restaurant_application.user.service.UserImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final LocalCredentialRepository localCredentialRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final RefreshTokenService refreshedTokenService;
    private final UserImageService userImageService;
    private final StorageUrlService storageUrlService;
    private final BranchRepository branchRepository;
    private final StaffBranchRepository staffBranchRepository;
    private final EmailService emailService;
    private final OtpRepository otpRepository;



    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if(localCredentialRepository.existsByEmail(request.email())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        User newUser = createAccount(request.displayName(), request.phone(), request.gender(), "CUSTOMER");

        LocalCredential localCredential = LocalCredential.builder()
                .email(request.email())
                .passwordHashed(passwordEncoder.encode(request.password()))
                .user(newUser)
                .build();

        LocalCredential saved = localCredentialRepository.save(localCredential);
        newUser.setLocalCredential(saved);


        return toAuthResponse(newUser);
    }

    @Transactional
    public AuthResponse registerAdmin(RegisterRequest request) {
        if(localCredentialRepository.existsByEmail(request.email())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        User newUser = createAccount(request.displayName(), request.phone(), request.gender(), "ADMIN");

        LocalCredential localCredential = LocalCredential.builder()
                .email(request.email())
                .passwordHashed(passwordEncoder.encode(request.password()))
                .user(newUser)
                .build();
        LocalCredential saved = localCredentialRepository.save(localCredential);
        newUser.setLocalCredential(saved);

        return toAuthResponse(newUser);
    }



    public User createAccount(String displayName, String phone, String gender, String role){

        User user = User.builder()
                .displayName(displayName)
                .role(role)
                .phone(phone)
                .gender(gender)
                .build();
        return userRepository.save(user);

    }


    public AuthResponse toAuthResponse(User user){
        return new AuthResponse(
                jwtService.generateToken(user),
                refreshedTokenService.issue(user),
                userMapper.toUserInfoResponse(user)
        );
    }

    public AuthResponse login(LoginRequest request) {
        LocalCredential localCredential = localCredentialRepository.findByEmail(request.email()).orElseThrow(()-> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), localCredential.getPasswordHashed())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        User user = localCredential.getUser();
        if(!"ACTIVE".equals(user.getStatus())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is disabled");
        }


        return toAuthResponse(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        User user = refreshedTokenService.validateAndConsume(request.refreshToken());
        return toAuthResponse(user);
    }

    public Void logOut(RefreshTokenRequest request) {
        refreshedTokenService.revokeIfPresent(request.refreshToken());
        return null;
    }


    
    @Transactional
    public UserInfoResponse registerStaff(String branchId, RegisterRequest request) {
        Branch branch = branchRepository.findById(branchId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found"));

        if(localCredentialRepository.existsByEmail(request.email())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        User newUser = createAccount(request.displayName(), request.phone(), request.gender(), "STAFF");

        LocalCredential localCredential = LocalCredential.builder()
                .email(request.email())
                .passwordHashed(passwordEncoder.encode(request.password()))
                .user(newUser)
                .build();
        LocalCredential saved = localCredentialRepository.save(localCredential);
        newUser.setLocalCredential(saved);

        StaffBranch staffBranch = StaffBranch.builder()

                .staff(newUser)
                .branch(branch)
                .build();

        staffBranchRepository.save(staffBranch);

       return userMapper.toUserInfoResponse(newUser);

    }



    @Transactional
    public String requestEmailVerification(String id) {
        User user = userRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        LocalCredential cred = user.getLocalCredential();
        if(cred == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        otpRepository.findByUserIdAndPurposeAndConsumedFalse(user.getId(), "VERIFY_EMAIL")
                .ifPresent(old -> old.setConsumed(true));
        String otp = OtpUtils.generateOtp();

        Otp otpEntity = Otp.builder()

                .user(user)
                .otp(otp)
                .purpose("VERIFY_EMAIL")
                .expiredAt(Instant.now().plus(10, ChronoUnit.MINUTES))
                .build();
        otpRepository.save(otpEntity);

        emailService.sendSimpleEmail(cred.getEmail(), "Email Verification", "Your OTP is: " + otp );

        return "An OTP has been sent to your email";

    }

    @Transactional
    public UserInfoResponse confirmEmailVerification(String id, String otp) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        LocalCredential cred = user.getLocalCredential();

        if (cred == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Local credential not found"
            );
        }

        Otp verificationOtp = otpRepository
                .findByUserIdAndPurposeAndConsumedFalse(
                        user.getId(), "VERIFY_EMAIL"
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "OTP not found"
                ));

        if (verificationOtp.getExpiredAt().isBefore(Instant.now())) {
            otpRepository.delete(verificationOtp);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "OTP expired"
            );
        }

        if (!verificationOtp.getOtp().equals(otp)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid OTP"
            );
        }

        cred.setIsVerify(true);
        verificationOtp.setConsumed(true);

        return userMapper.toUserInfoResponse(user);
    }

    @Transactional
    public String changePass(String id, ChangePassRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        LocalCredential cred = user.getLocalCredential();

        if (cred == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Local credential not found"
            );
        }

        if(!cred.getIsVerify()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email not verified"
            );
        }

        if (!passwordEncoder.matches(
                request.oldPass(),
                cred.getPasswordHashed()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Incorrect old password"
            );
        }

        cred.setPasswordHashed(
                passwordEncoder.encode(request.newPass())
        );

        return "Password changed successfully";
    }

    public String testEmail(String email, String subject, String content) {
        emailService.sendSimpleEmail(email, subject, content);
        return "Email sent successfully";
    }

    @Transactional
    public String requestForgotPassword(String email) {
        LocalCredential localCredential = localCredentialRepository.findByEmail(email).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Email not found"));
        if(!localCredential.getIsVerify()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email not verified");
        }
        otpRepository.findByUserIdAndPurposeAndConsumedFalse(
                        localCredential.getUser().getId(), "FORGOT_PASSWORD")
                .ifPresent(old -> old.setConsumed(true));

        String otp = OtpUtils.generateOtp();

        Otp otpEntity = Otp.builder()
                .user(localCredential.getUser())
                .otp(otp)
                .purpose("FORGOT_PASSWORD")
                .expiredAt(Instant.now().plus(10, ChronoUnit.MINUTES))
                .build();
        otpRepository.save(otpEntity);
        emailService.sendSimpleEmail(email, "Forgot Password", "Your OTP is: " + otp);
        return "An OTP has been sent to your email";
    }

    @Transactional
    public String confirmForgotPassword(VerifyForgotPassRequest request) {
        LocalCredential credential = localCredentialRepository.findByEmail(request.email()).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Email not found"));

        User user = credential.getUser();

        if(user.getLocalCredential() == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        if(!user.getLocalCredential().getIsVerify()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email not verified");
        }
        Otp verificationOtp  = otpRepository.findByUserIdAndPurposeAndConsumedFalse(user.getId(), request.verifyRequest().purpose()).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "OTP not found"));

        if (verificationOtp.getExpiredAt().isBefore(Instant.now())) {
            otpRepository.delete(verificationOtp);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "OTP expired"
            );
        }

        if (!verificationOtp.getOtp().equals(request.verifyRequest().otp())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid OTP"
            );
        }

        verificationOtp.setConsumed(true);

        credential.setPasswordHashed(passwordEncoder.encode(request.newPass()));
        return "Password changed successfully";


    }
}
