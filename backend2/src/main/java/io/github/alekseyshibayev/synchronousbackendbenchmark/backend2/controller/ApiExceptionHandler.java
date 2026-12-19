package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.controller;

import io.github.alekseyshibayev.synchronousbackendbenchmark.backend2.model.ErrorResponse;
import io.github.alekseyshibayev.synchronousbackendbenchmark.common.message.MessageContract;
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
        String message = "Некорректное тело запроса";
        if (fieldError != null) {
            if (fieldError.getField().startsWith("items")) {
                message = "Поле items обязательно: от " + MessageContract.MIN_ITEM_COUNT + " до "
                        + MessageContract.MAX_ITEM_COUNT
                        + " элементов с непустыми key (до 100 символов) и value (до 500 символов)";
            } else {
                message = switch (fieldError.getField()) {
                    case "externalId" -> "Поле externalId обязательно, не должно быть пустым и длиннее 100 символов";
                    case "text" -> "Поле text обязательно, не должно быть пустым и длиннее 1000 символов";
                    default -> fieldError.getDefaultMessage() == null ? message : fieldError.getDefaultMessage();
                };
            }
        }
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException exception) {
        return error(HttpStatus.BAD_REQUEST, "Некорректный JSON-запрос: проверьте типы и значения полей");
    }

    private static ResponseEntity<ErrorResponse> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse().message(message));
    }
}
