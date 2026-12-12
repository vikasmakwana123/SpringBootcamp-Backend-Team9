package com.vikasmakwana.studentplacementportal.admin.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AdminExceptionHandler {

    @ExceptionHandler(AdminResourceNotFoundException.class)
    ResponseEntity<AdminErrorResponse> handleResourceNotFound(AdminResourceNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new AdminErrorResponse(HttpStatus.NOT_FOUND.value(), exception.getMessage()));
    }

    public record AdminErrorResponse(int status, String message) {
    }
}
