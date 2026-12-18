package com.shopchain.domain.exception;

/** Қоймада тауар жеткіліксіз болғанда лақтырылады. */
public class InsufficientStockException extends ShopException {
    public InsufficientStockException(String productName) {
        super("Қоймада тауар жеткіліксіз: " + productName);
    }
}
