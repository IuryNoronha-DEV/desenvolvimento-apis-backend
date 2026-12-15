
package br.com.techx.aula_sb.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ApiError createError(
            HttpStatus status,
            String error,
            String message,
            List<ApiError.FieldError> details) {

        return new ApiError(
                status.value(),
                error,
                message,
                details,
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException ex) {

        List<ApiError.FieldError> details =
                ex.getBindingResult().getFieldErrors()
                        .stream()
                        .map(fieldError -> new ApiError.FieldError(
                                fieldError.getField(),
                                fieldError.getDefaultMessage()
                        ))
                        .toList();

        ApiError error = createError(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Os dados fornecidos são inválidos.",
                details
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(AlunoNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
            AlunoNotFoundException ex) {

        ApiError error = createError(
                HttpStatus.NOT_FOUND,
                "NOT_FOUND",
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(AlunoAlreadyExistsException.class)
    public ResponseEntity<ApiError> handleDuplicate(
            AlunoAlreadyExistsException ex) {

        ApiError error = createError(
                HttpStatus.CONFLICT,
                "RESOURCE_ALREADY_EXISTS",
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleInvalidJson(
            HttpMessageNotReadableException ex) {

        ApiError error = createError(
                HttpStatus.BAD_REQUEST,
                "INVALID_JSON",
                "O corpo da requisição contém um JSON inválido.",
                List.of()
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleRouteNotFound(
            NoResourceFoundException ex) {

        ApiError error = createError(
                HttpStatus.NOT_FOUND,
                "ROUTE_NOT_FOUND",
                "A rota solicitada não foi encontrada.",
                List.of()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneral(
            Exception ex) {

        System.err.println("ERRO INTERNO NO SERVIDOR:");
        ex.printStackTrace();

        ApiError error = createError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_SERVER_ERROR",
                "Erro interno no servidor. Tente novamente mais tarde.",
                List.of()
        );

        return ResponseEntity.status(
                HttpStatus.INTERNAL_SERVER_ERROR
        ).body(error);
    }
}
