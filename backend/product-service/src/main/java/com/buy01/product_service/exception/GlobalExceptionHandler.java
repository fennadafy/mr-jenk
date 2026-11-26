package com.buy01.product_service.exception;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.mongodb.MongoSocketException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private ErrorResponse createErrResponse(
                        HttpStatus status,
                        String message,
                        String path,
                        Map<String, String> fields) {

                return new ErrorResponse(
                                message,
                                status,
                                status.getReasonPhrase(),
                                path,
                                fields);
        }

        @ExceptionHandler(AppException.class)
        public ResponseEntity<ErrorResponse> handleAppException(AppException myAppExcp, HttpServletRequest req) {
                ErrorResponse err = createErrResponse(
                                myAppExcp.getStatus(),
                                myAppExcp.getMessage(),
                                req.getRequestURL().toString(),
                                null);
                return ResponseEntity.status(myAppExcp.getStatus()).body(err);
        }

        @ExceptionHandler(RestClientResponseException.class)
        public ResponseEntity<ErrorResponse> handleDownstreamException(RestClientResponseException ex,
                        HttpServletRequest req) {
                System.out.println("--------------------------------------------------------EXCEPTION");
                ErrorResponse err = createErrResponse(HttpStatus.valueOf(ex.getStatusCode().value()),
                                ex.getResponseBodyAsString(),
                                req.getRequestURI(),
                                null);
                return ResponseEntity.status(ex.getStatusCode()).body(err);
        }

        @ExceptionHandler(MaxUploadSizeExceededException.class)
        public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceeded(
                        MaxUploadSizeExceededException ex, HttpServletRequest req) {
                ErrorResponse err = createErrResponse(HttpStatus.CONTENT_TOO_LARGE,
                                "file size exceeds the maximum allowed limit",
                                req.getRequestURI(),
                                null);
                return ResponseEntity.status(ex.getStatusCode()).body(err);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exp,
                        HttpServletRequest req) {
                Map<String, String> errs = new HashMap<>();

                exp.getBindingResult().getFieldErrors().forEach(error -> {
                        errs.putIfAbsent(error.getField(), error.getDefaultMessage());
                });

                ErrorResponse err = createErrResponse(
                                HttpStatus.BAD_REQUEST,
                                "Validation failed",
                                req.getRequestURI(),
                                errs);

                return ResponseEntity.badRequest().body(err);
        }

        @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
        public ResponseEntity<ErrorResponse> handleMethodException(HttpRequestMethodNotSupportedException exp,
                        HttpServletRequest req) {
                ErrorResponse err = createErrResponse(
                                HttpStatus.METHOD_NOT_ALLOWED,
                                "HTTP Method not allowed",
                                req.getRequestURI(),
                                null);

                return ResponseEntity.status(err.getStatus()).body(err);
        }

        @ExceptionHandler(DuplicateKeyException.class)
        public ResponseEntity<ErrorResponse> handleDuplicationException(DuplicateKeyException exp,
                        HttpServletRequest req) {
                ErrorResponse err = createErrResponse(
                                HttpStatus.CONFLICT,
                                "Duplicate value detected.",
                                req.getRequestURI(),
                                null);

                return ResponseEntity.status(err.getStatus()).body(err);
        }

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ErrorResponse> handleRequestFormaException(HttpMessageNotReadableException exp,
                        HttpServletRequest req) {
                ErrorResponse err = createErrResponse(
                                HttpStatus.BAD_REQUEST,
                                "Request body is invalid or malformed",
                                req.getRequestURI(),
                                null);

                return ResponseEntity.status(err.getStatus()).body(err);
        }

        @ExceptionHandler(DataAccessResourceFailureException.class)
        public ResponseEntity<ErrorResponse> handleDataAccessException(DataAccessResourceFailureException exp,
                        HttpServletRequest req) {
                ErrorResponse err = createErrResponse(
                                HttpStatus.SERVICE_UNAVAILABLE,
                                "The database is currently unavailable. Please try again later",
                                req.getRequestURI(),
                                null);

                return ResponseEntity.status(err.getStatus()).body(err);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGeneralException(
                        Exception exp,
                        HttpServletRequest req) {

                System.out.println("--------------------------PRODUCT TRACK EXCEPTION ");
                System.out.println(exp.getClass());
                System.out.println(exp.getClass().getName());
                System.out.println("EXCEPTION MESSAGE: " + exp.getMessage());
                exp.printStackTrace();
                System.out.println("----------------------------------------------------");

                if (exp instanceof MongoSocketException) {

                        ErrorResponse err = createErrResponse(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "The database is currently unavailable. Please try again later",
                                        req.getRequestURI(), null);

                        return ResponseEntity.status(err.getStatus()).body(err);
                }

                ErrorResponse err = createErrResponse(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "something went wrong",
                                req.getRequestURI(),
                                null);

                return ResponseEntity.status(err.getStatus()).body(err);
        }

}