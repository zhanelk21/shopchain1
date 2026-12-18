package com.shopchain.domain.entity;

public enum EmployeeRole {
    MANAGER("Менеджер"), CASHIER("Кассир"), STOREKEEPER("Қойма меңгерушісі");
    private final String title;
    EmployeeRole(String title) { this.title = title; }
    public String title() { return title; }
    @Override public String toString() { return title; }
}
