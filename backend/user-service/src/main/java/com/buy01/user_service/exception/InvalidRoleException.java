package com.buy01.user_service.exception;

public class InvalidRoleException extends RuntimeException {
    public InvalidRoleException() {
        super("Role must be CLIENT or SELLER");
    }
}