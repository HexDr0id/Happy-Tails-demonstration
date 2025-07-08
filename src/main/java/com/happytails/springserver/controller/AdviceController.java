package com.happytails.springserver.controller;

import com.happytails.springserver.validation.UserAlreadyExsistException;
import com.happytails.springserver.validation.ValidationErrorResponse;
import com.happytails.springserver.validation.Violation;
import com.happytails.springserver.validation.WrongConfirmCodeException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class AdviceController {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponse onMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        final List<Violation> violations = e.getBindingResult().getFieldErrors().stream()
                .map(error -> new Violation(error.getField(), error.getDefaultMessage()))
                .collect(Collectors.toList());
        return new ValidationErrorResponse(violations);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponse onUserAlreadyExistException(UserAlreadyExsistException e) {
        return new ValidationErrorResponse(List.of(new Violation("login", e.getMessage())));
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponse onUsernameNotFoundException(UsernameNotFoundException e) {
        return new ValidationErrorResponse(List.of(new Violation("login", e.getMessage())));
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponse onNullPointerException(NullPointerException e) {
        return new ValidationErrorResponse(List.of(new Violation("Ошибка!", e.getMessage())));
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponse onWrongConfirmCodeException(WrongConfirmCodeException e) {
        return new ValidationErrorResponse(List.of(new Violation("code", e.getMessage())));
    }
}
