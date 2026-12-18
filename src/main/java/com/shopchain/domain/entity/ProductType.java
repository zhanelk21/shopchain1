package com.shopchain.domain.entity;

public enum ProductType {
    FOOD("Азық-түлік"), ELECTRONICS("Электроника"), CLOTHING("Киім");
    private final String title;
    ProductType(String title) { this.title = title; }
    public String title() { return title; }
    @Override public String toString() { return title; }
}
