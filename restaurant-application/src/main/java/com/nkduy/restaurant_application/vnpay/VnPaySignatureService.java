package com.nkduy.restaurant_application.vnpay;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class VnPaySignatureService {

    private static final String HMAC_SHA512 = "HmacSHA512";

    private final VnPayProperties properties;

    public String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA512);

            SecretKeySpec secretKey = new SecretKeySpec(
                    properties.hashSecret().getBytes(StandardCharsets.UTF_8),
                    HMAC_SHA512
            );

            mac.init(secretKey);

            byte[] hash = mac.doFinal(
                    data.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Failed to generate VNPAY signature", e
            );
        }
    }

    public boolean verify(String data, String receivedSignature) {
        if (receivedSignature == null
                || !receivedSignature.matches("(?i)[0-9a-f]{128}")) {
            return false;
        }

        String expectedSignature = sign(data);

        return MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.US_ASCII),
                receivedSignature.toLowerCase(Locale.ROOT)
                        .getBytes(StandardCharsets.US_ASCII)
        );
    }
}