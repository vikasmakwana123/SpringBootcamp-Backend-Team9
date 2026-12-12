package com.vikasmakwana.studentplacementportal.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class AuthExceptionHandler {

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    ResponseEntity<ApiError> handleEmailAlreadyRegistered() {
        return error(HttpStatus.CONFLICT, "An account with this email already exists.");
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<ApiError> handleInvalidCredentials() {
        return error(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
    }

    @ExceptionHandler(AccountDisabledException.class)
    ResponseEntity<ApiError> handleAccountDisabled() {
        return error(HttpStatus.FORBIDDEN, "Account disabled.");
    }

    @ExceptionHandler(AdminRegistrationNotAllowedException.class)
    ResponseEntity<ApiError> handleAdminRegistrationNotAllowed() {
        return error(HttpStatus.FORBIDDEN, "Admin accounts cannot be created through public registration.");
    }

    @ExceptionHandler(InvalidPasswordException.class)
    ResponseEntity<ApiError> handleInvalidPassword() {
        return error(HttpStatus.BAD_REQUEST, "Password must not exceed 72 UTF-8 bytes.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseEntity<ApiError> error(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ApiError(status.value(), status.getReasonPhrase(), message));
    }

    public record ApiError(int status, String error, String message) {
    }
}
