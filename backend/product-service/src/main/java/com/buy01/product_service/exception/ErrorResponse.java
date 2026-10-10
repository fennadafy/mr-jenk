package com.buy01.product_service.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponse {
    private String errMessage;
    private HttpStatus status;
    private String error;
    private String path;
    private Map<String, String> fields;

}