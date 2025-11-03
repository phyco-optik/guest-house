package com.guesthouse.backend.exception;

import org.springframework.http.HttpStatus;

public class PaymentProcessingException extends BaseException {

    public PaymentProcessingException(String message) {
        super(message, "PAYMENT_PROCESSING_ERROR", HttpStatus.BAD_REQUEST);
    }

    public PaymentProcessingException(String message, String errorCode) {
        super(message, errorCode, HttpStatus.BAD_REQUEST);
    }
}