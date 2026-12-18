package com.shopchain.domain.entity;

import java.math.BigDecimal;

public class Storekeeper extends Employee {
    public Storekeeper(String fullName, String phone, Long branchId, BigDecimal baseSalary) {
        super(fullName, phone, branchId, baseSalary);
    }
    @Override public EmployeeRole role() { return EmployeeRole.STOREKEEPER; }
    @Override public BigDecimal bonusRate() { return new BigDecimal("0.00"); }
}
