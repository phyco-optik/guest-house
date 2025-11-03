package com.guesthouse.backend.exception;

import org.springframework.http.HttpStatus;

public class DatabaseException extends BaseException {

    public DatabaseException(String message) {
        super(message, "DATABASE_ERROR", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, "DATABASE_ERROR", HttpStatus.INTERNAL_SERVER_ERROR, cause);
    }
}