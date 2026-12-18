package com.shopchain.domain.exception;

/** Жүйенің барлық бизнес-қателерінің базалық класы (checked exception). */
public class ShopException extends Exception {
    public ShopException(String message) { super(message); }
    public ShopException(String message, Throwable cause) { super(message, cause); }
}
