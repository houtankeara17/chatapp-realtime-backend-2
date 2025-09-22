package com.keara.chatapp_backend.exception;

import com.keara.chatapp_backend.base.PayloadApi;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomBusinessException.class)
    public ResponseEntity<PayloadApi<?>> handleBusinessException(CustomBusinessException ex) {
        PayloadApi<Object> response = PayloadApi.builder()
                .success(false)
                .code(HttpStatus.BAD_REQUEST.value())
                .message("Business Error")
                .error(ex.getMessage())
                .payload(null)
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<PayloadApi<?>> handleGeneralException(Exception ex) {
        PayloadApi<Object> response = PayloadApi.builder()
                .success(false)
                .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Internal Server Error")
                .error(ex.getMessage())
                .payload(null)
                .build();

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}