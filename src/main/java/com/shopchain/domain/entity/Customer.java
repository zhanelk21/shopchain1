package com.shopchain.domain.entity;

/** Адалдық картасы бар клиент. */
public class Customer extends Person {
    private String cardNumber;
    private int points;

    public Customer(String fullName, String phone, String cardNumber, int points) {
        super(fullName, phone);
        this.cardNumber = cardNumber; this.points = points;
    }
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = Math.max(0, points); }
    public void addPoints(int delta) { setPoints(points + delta); }
    public LoyaltyTier tier() { return LoyaltyTier.forPoints(points); }
}
