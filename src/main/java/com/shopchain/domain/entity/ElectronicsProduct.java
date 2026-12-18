package com.shopchain.domain.entity;

import java.math.BigDecimal;

public class ElectronicsProduct extends Product {
    private int warrantyMonths;

    public ElectronicsProduct(String sku, String name, BigDecimal price, int warrantyMonths) {
        super(sku, name, price);
        this.warrantyMonths = warrantyMonths;
    }
    public int getWarrantyMonths() { return warrantyMonths; }
    public void setWarrantyMonths(int warrantyMonths) { this.warrantyMonths = warrantyMonths; }

    @Override public ProductType type() { return ProductType.ELECTRONICS; }
    @Override public String extraValue() { return String.valueOf(warrantyMonths); }
    @Override public String describe() { return "Кепілдік: " + warrantyMonths + " ай"; }
}
