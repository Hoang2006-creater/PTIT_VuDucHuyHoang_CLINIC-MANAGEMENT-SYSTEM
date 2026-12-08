package com.cliniccare.common.response;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private boolean success;
    private String code;
    private String message;
    private Map<String, Object> errors;
    private Instant timestamp;

    public static ErrorResponse of(String code, String message) {
        return of(code, message, Collections.emptyMap());
    }

    public static ErrorResponse of(String code, String message, Map<String, Object> errors) {
        return ErrorResponse.builder()
                .success(false)
                .code(code)
                .message(message)
                .errors(errors != null ? errors : Collections.emptyMap())
                .timestamp(Instant.now())
                .build();
    }
}
