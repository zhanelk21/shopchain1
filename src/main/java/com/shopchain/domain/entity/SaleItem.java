package com.shopchain.domain.entity;

import java.math.BigDecimal;

/** Сатылым жолы. Сатылымның бөлігі (композиция): Sale-сыз өмір сүрмейді. */
public class SaleItem {
    private final Long productId;
    private final String productName;
    private final int quantity;
    private final BigDecimal unitPrice;

    public SaleItem(Long productId, String productName, int quantity, BigDecimal unitPrice) {
        this.productId = productId; this.productName = productName;
        this.quantity = quantity; this.unitPrice = unitPrice;
    }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal lineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
