package com.shopchain.domain.entity;

/** Адам (қызметкер, клиент) үшін ортақ абстрактілі класс. */
public abstract class Person extends BaseEntity {
    private String fullName, phone;

    protected Person(String fullName, String phone) { this.fullName = fullName; this.phone = phone; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
