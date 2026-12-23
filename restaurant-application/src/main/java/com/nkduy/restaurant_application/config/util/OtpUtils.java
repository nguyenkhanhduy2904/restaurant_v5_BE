package com.nkduy.restaurant_application.config.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
@Component
public class OtpUtils {
    private static final String CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final SecureRandom RANDOM = new SecureRandom();

    private OtpUtils() {}

    public static String generateOtp() {
        StringBuilder otp = new StringBuilder(8);

        for (int i = 0; i < 8; i++) {
            otp.append(CHARACTERS.charAt(
                    RANDOM.nextInt(CHARACTERS.length())
            ));
        }

        return otp.toString().toUpperCase();
    }
}
