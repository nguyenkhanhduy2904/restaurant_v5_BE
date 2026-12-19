package com.nkduy.restaurant_application.vnpay;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class VnPayParameterUtils {

    private VnPayParameterUtils() {}

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.US_ASCII);
    }

    /** Sorted, encoded "key=value" pairs. Used for BOTH hashing and the URL. */
    public static String buildHashData(Map<String, String> parameters) {
        return new TreeMap<>(parameters).entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().isEmpty())
                .filter(e -> !e.getKey().equals("vnp_SecureHash")
                        && !e.getKey().equals("vnp_SecureHashType"))
                .map(e -> e.getKey() + "=" + encode(e.getValue()))
                .collect(Collectors.joining("&"));
    }

//    public static String buildQueryString(Map<String, String> parameters) {
//        return buildHashData(parameters); // same output; SecureHash is added separately
//    }
}