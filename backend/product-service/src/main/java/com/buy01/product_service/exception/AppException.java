package com.buy01.product_service.exception;

import java.util.Objects;

import org.springframework.http.HttpStatus;
import lombok.Getter;

@Getter
public class AppException extends RuntimeException {

    private final HttpStatus status;

    public AppException(String errMssg, HttpStatus status) {
        super(errMssg);
        this.status = Objects.requireNonNull(status, "HTTP status cannot be null");
    }
}