package com.shopchain.domain.entity;

import java.math.BigDecimal;

public class ClothingProduct extends Product {
    private String size;

    public ClothingProduct(String sku, String name, BigDecimal price, String size) {
        super(sku, name, price);
        this.size = size;
    }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    @Override public ProductType type() { return ProductType.CLOTHING; }
    @Override public String extraValue() { return size; }
    @Override public String describe() { return "Өлшемі: " + size; }
}
