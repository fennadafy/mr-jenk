package com.buy01.user_service.exception;

public class InvalidAvatarException extends RuntimeException {   // user's fault -> 400
    public InvalidAvatarException(String message) { super(message); }
}