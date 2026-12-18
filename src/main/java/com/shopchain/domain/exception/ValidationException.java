package com.shopchain.domain.exception;

/** Енгізілген деректерді тексеру қатесі. */
public class ValidationException extends ShopException {
    public ValidationException(String message) { super(message); }
    public ValidationException(String message, Throwable cause) { super(message, cause); }
}
