package com.nkduy.restaurant_application.auth.dto;

import com.nkduy.restaurant_application.exception.ErrorCode;

import java.util.List;
import java.util.Map;

/**
 * The app translates {@code code} using {@code params}; {@code message} is English, for logs.
 * {@code fields} is only set for validation errors.
 */
public record ApiResponse <T>(boolean success, T data, String message,
                              ErrorCode code, Map<String, Object> params, List<FieldError> fields) {

    /** One invalid request field. {@code rule} is the constraint name, such as NotBlank or Size. */
    public record FieldError(String field, String rule, Map<String, Object> params) {}

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, null, null, null);
    }
    // For errors that have no code yet.
    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, null, message, null, null, null);
    }
    public static <T> ApiResponse<T> fail(ErrorCode code) {
        return fail(code, code.getDefaultMessage(), null);
    }
    public static <T> ApiResponse<T> fail(ErrorCode code, String message, Map<String, Object> params) {
        return new ApiResponse<>(false, null, message, code, params, null);
    }
    public static <T> ApiResponse<T> invalid(String message, List<FieldError> fields) {
        return new ApiResponse<>(false, null, message, ErrorCode.VALIDATION_FAILED, null, fields);
    }
}
