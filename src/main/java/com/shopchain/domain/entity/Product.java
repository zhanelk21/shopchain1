package com.shopchain.domain.entity;

import java.math.BigDecimal;

/** Тауар: абстрактілі класс. Әр санат өз ерекшелігін (полиморфизм) іске асырады. */
public abstract class Product extends BaseEntity {
    private String sku, name;
    private BigDecimal price;

    protected Product(String sku, String name, BigDecimal price) {
        this.sku = sku; this.name = name; this.price = price;
    }
    public abstract ProductType type();
    /** Санатқа тән қосымша өрістің мәтіндік түрі (дерекқорда сақталады). */
    public abstract String extraValue();
    public abstract String describe();
    /** Қазіргі сатылым бағасы: кейбір санаттарда ережеге қарай өзгереді. */
    public BigDecimal currentPrice() { return price; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
