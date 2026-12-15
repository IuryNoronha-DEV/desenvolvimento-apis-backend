
package br.com.techx.aula_sb.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ApiError(
        int status,
        String error,
        String message,
        List<FieldError> details,
        LocalDateTime timestamp
) {
    public record FieldError(
            String field,
            String message
    ) {}
}
