package com.shopchain.domain.exception;

/** Жазба табылмады. */
public class NotFoundException extends ShopException {
    public NotFoundException(String message) { super(message); }
    public NotFoundException(String message, Throwable cause) { super(message, cause); }
}
