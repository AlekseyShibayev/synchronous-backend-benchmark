package io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.web;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.api.model.ErrorResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkExecutionException;
import io.github.alekseyshibayev.synchronousbackendbenchmark.backend1.benchmark.BenchmarkService;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageContract;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        FieldError fieldError = exception.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
        String message = "Некорректный запрос";
        if (fieldError != null) {
            message = switch (fieldError.getField()) {
                case "count" -> "Количество сообщений должно быть от "
                        + BenchmarkService.MIN_COUNT + " до " + BenchmarkService.MAX_COUNT;
                case "itemCount" -> "Количество элементов в сообщении должно быть от "
                        + MessageContract.MIN_ITEM_COUNT + " до " + MessageContract.MAX_ITEM_COUNT;
                case "protocol" -> "Укажите протокол REST или GRPC";
                default -> fieldError.getDefaultMessage() == null ? message : fieldError.getDefaultMessage();
            };
        }
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException exception) {
        return error(HttpStatus.BAD_REQUEST, "Некорректный JSON-запрос: проверьте типы и значения полей");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
        boolean itemCountViolation = exception.getConstraintViolations().stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().endsWith("itemCount"));
        String message = itemCountViolation
                ? "Количество элементов в сообщении должно быть от "
                        + MessageContract.MIN_ITEM_COUNT + " до " + MessageContract.MAX_ITEM_COUNT
                : "Некорректный запрос";
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException exception) {
        String message = exception.getMessage() == null ? "Некорректный запрос" : exception.getMessage();
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(BenchmarkExecutionException.class)
    public ResponseEntity<ErrorResponse> handleBackend2Failure(BenchmarkExecutionException exception) {
        return error(HttpStatus.BAD_GATEWAY, exception.getMessage());
    }

    private static ResponseEntity<ErrorResponse> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse().message(message));
    }
}
