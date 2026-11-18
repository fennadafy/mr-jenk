package com.buy01.user_service.exception;

public class MediaServiceException extends RuntimeException {    // media's fault -> 502
    public MediaServiceException(String message) { super(message); }
}
