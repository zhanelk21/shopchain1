package com.shopchain.domain.entity;

public enum PaymentMethod {
    CASH("Қолма-қол"), CARD("Карта"), TRANSFER("Аударым");
    private final String title;
    PaymentMethod(String title) { this.title = title; }
    public String title() { return title; }
    @Override public String toString() { return title; }
}
