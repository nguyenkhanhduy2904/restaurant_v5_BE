package com.nkduy.restaurant_application.config.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.exception.ApiException;
import com.nkduy.restaurant_application.exception.ErrorCode;
import jakarta.validation.ConstraintViolation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    // Errors with a code the app can translate
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Void>> handleApi(ApiException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(ApiResponse.fail(ex.getCode(), ex.getReason(), ex.getParams()));
    }

    //ResponseStatusException throws that have no code yet
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleStatus(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(ApiResponse.fail(ex.getReason()));
    }

    // @Valid failures on @RequestBody
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        List<FieldError> errors = ex.getBindingResult().getFieldErrors();
        String message = errors.stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        List<ApiResponse.FieldError> fields = errors.stream()
                .map(e -> new ApiResponse.FieldError(e.getField(), e.getCode(), constraintParams(e)))
                .toList();
        return ResponseEntity.badRequest().body(ApiResponse.invalid(message, fields));
    }

    // The values of the constraint, such as min and max of @Size.
    private Map<String, Object> constraintParams(FieldError error) {
        Map<String, Object> params = new LinkedHashMap<>();
        if (error.contains(ConstraintViolation.class)) {
            error.unwrap(ConstraintViolation.class).getConstraintDescriptor().getAttributes()
                    .forEach((name, value) -> {
                        boolean plainValue = value instanceof Number || value instanceof Boolean
                                || value instanceof String;
                        if (plainValue && !"message".equals(name)) {
                            params.put((String) name, value);
                        }
                    });
        }
        return params;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadBody(HttpMessageNotReadableException ex) {
        return respond(ErrorCode.MALFORMED_REQUEST);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        // 401 = no valid token, 403 = signed in with the wrong role.
        // The app only refreshes its token when it gets a 401.
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean signedIn = auth != null && !(auth instanceof AnonymousAuthenticationToken);
        return respond(signedIn ? ErrorCode.ACCESS_DENIED : ErrorCode.SIGN_IN_REQUIRED);
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ApiResponse<Void>> handleNoEndpoint(Exception ex) {
        return respond(ErrorCode.ENDPOINT_NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleWrongMethod(HttpRequestMethodNotSupportedException ex) {
        HttpHeaders headers = ex.getHeaders(); // carries the Allow header
        return ResponseEntity.status(ErrorCode.METHOD_NOT_ALLOWED.getStatus())
                .headers(headers)
                .body(ApiResponse.fail(ErrorCode.METHOD_NOT_ALLOWED));
    }

    //fall back for unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return respond(ErrorCode.INTERNAL_ERROR);
    }

    private ResponseEntity<ApiResponse<Void>> respond(ErrorCode code) {
        return ResponseEntity.status(code.getStatus()).body(ApiResponse.fail(code));
    }
}
