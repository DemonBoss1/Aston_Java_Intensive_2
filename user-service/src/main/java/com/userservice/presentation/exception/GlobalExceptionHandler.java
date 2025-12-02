package com.userservice.presentation.exception;

import com.userservice.presentation.dto.RestApiResponse;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<RestApiResponse<Void>> handleUserNotFoundException(UserNotFoundException ex) {
        RestApiResponse<Void> response = RestApiResponse.error(ex.getMessage());

        response.add(linkTo(methodOn(com.userservice.presentation.controller.UserController.class)
                .getAllUsers(0, 10, "createdAt", "desc")).withRel("all-users"));

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<RestApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex) {
        RestApiResponse<Void> response = RestApiResponse.error(ex.getMessage());

        response.add(linkTo(methodOn(com.userservice.presentation.controller.UserController.class)
                .getAllUsers(0, 10, "createdAt", "desc")).withRel("all-users"));

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<RestApiResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        RestApiResponse<Map<String, String>> response = RestApiResponse.error("Ошибка валидации");
        response.setData(errors);

        response.add(linkTo(methodOn(com.userservice.presentation.controller.UserController.class)
                .getAllUsers(0, 10, "createdAt", "desc")).withRel("all-users"));

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<RestApiResponse<Void>> handleGlobalException(Exception ex) {
        RestApiResponse<Void> response = RestApiResponse.error("Внутренняя ошибка сервера: " + ex.getMessage());

        response.add(linkTo(methodOn(com.userservice.presentation.controller.UserController.class)
                .getAllUsers(0, 10, "createdAt", "desc")).withRel("all-users"));

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}