package com.shopchain.domain.exception;

/** Дерекқормен жұмыс кезіндегі қате. */
public class RepositoryException extends ShopException {
    public RepositoryException(String message) { super(message); }
    public RepositoryException(String message, Throwable cause) { super(message, cause); }
}
