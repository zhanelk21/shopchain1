package com.shopchain.domain.entity;

import java.math.BigDecimal;

public class Cashier extends Employee {
    public Cashier(String fullName, String phone, Long branchId, BigDecimal baseSalary) {
        super(fullName, phone, branchId, baseSalary);
    }
    @Override public EmployeeRole role() { return EmployeeRole.CASHIER; }
    @Override public BigDecimal bonusRate() { return new BigDecimal("0.01"); }
}
