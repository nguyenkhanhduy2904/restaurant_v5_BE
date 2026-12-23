package com.nkduy.restaurant_application.exception;

import lombok.Getter;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/** An error the app can translate: a code plus the values that go into the translated sentence. */
@Getter
public class ApiException extends ResponseStatusException {
    private final ErrorCode code;
    private final Map<String, Object> params;

    public ApiException(ErrorCode code) {
        this(code, Map.of());
    }

    public ApiException(ErrorCode code, Map<String, Object> params) {
        this(code, params, fill(code.getDefaultMessage(), params));
    }

    /** For a log message that says more than the code's default text. */
    public ApiException(ErrorCode code, Map<String, Object> params, String message) {
        super(code.getStatus(), message);
        this.code = code;
        this.params = Map.copyOf(params);
    }

    private static String fill(String template, Map<String, Object> params) {
        String message = template;
        for (Map.Entry<String, Object> param : params.entrySet()) {
            message = message.replace("{" + param.getKey() + "}", String.valueOf(param.getValue()));
        }
        return message;
    }
}
