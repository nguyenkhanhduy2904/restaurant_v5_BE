package com.nkduy.restaurant_application.vnpay;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class VnPayParameterUtils {

    private VnPayParameterUtils() {
    }

    /**
     * Builds the canonical query string used for signing.
     */
    public static String buildHashData(Map<String, String> parameters) {
        return parameters.entrySet().stream()
                .filter(entry -> entry.getValue() != null
                        && !entry.getValue().isBlank())
                .filter(entry -> !entry.getKey().equals("vnp_SecureHash")
                        && !entry.getKey().equals("vnp_SecureHashType"))
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> URLEncoder.encode(
                        entry.getKey(), StandardCharsets.UTF_8
                ) + "=" + URLEncoder.encode(
                        entry.getValue(), StandardCharsets.UTF_8
                ))
                .collect(Collectors.joining("&"));
    }

    /**
     * Builds the query string appended to the payment URL.
     */
    public static String buildQueryString(Map<String, String> parameters) {
        return new TreeMap<>(parameters).entrySet().stream()
                .filter(entry -> entry.getValue() != null)
                .map(entry -> URLEncoder.encode(
                        entry.getKey(), StandardCharsets.UTF_8
                ) + "=" + URLEncoder.encode(
                        entry.getValue(), StandardCharsets.UTF_8
                ))
                .collect(Collectors.joining("&"));
    }
}