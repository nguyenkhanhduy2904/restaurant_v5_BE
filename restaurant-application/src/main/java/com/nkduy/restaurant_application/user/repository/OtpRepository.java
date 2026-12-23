package com.nkduy.restaurant_application.user.repository;

import com.nkduy.restaurant_application.user.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpRepository extends JpaRepository<Otp, String> {
    Optional<Otp> findByUserIdAndPurposeAndConsumedFalse(
            String userId,
            String purpose
    );


    void deleteByUserIdAndPurpose(
            String userId,
            String purpose
    );
}
