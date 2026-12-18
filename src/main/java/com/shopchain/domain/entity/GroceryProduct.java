package com.shopchain.domain.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/** Азық-түлік: жарамдылық мерзімі таусылуға 2 күн қалғанда баға 20%-ға түседі. */
public class GroceryProduct extends Product {
    private static final BigDecimal MARKDOWN = new BigDecimal("0.80");
    private LocalDate expiryDate;

    public GroceryProduct(String sku, String name, BigDecimal price, LocalDate expiryDate) {
        super(sku, name, price);
        this.expiryDate = expiryDate;
    }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public long daysLeft() { return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate); }

    @Override public ProductType type() { return ProductType.FOOD; }
    @Override public String extraValue() { return expiryDate.toString(); }
    @Override public BigDecimal currentPrice() {
        return daysLeft() <= 2 ? getPrice().multiply(MARKDOWN).setScale(2, RoundingMode.HALF_UP) : getPrice();
    }
    @Override public String describe() {
        String base = "Жарамдылық: " + expiryDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        return daysLeft() <= 2 ? base + " · −20%" : base;
    }
}
