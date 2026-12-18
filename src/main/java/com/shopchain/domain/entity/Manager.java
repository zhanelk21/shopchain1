package com.shopchain.domain.entity;

import java.math.BigDecimal;

public class Manager extends Employee {
    public Manager(String fullName, String phone, Long branchId, BigDecimal baseSalary) {
        super(fullName, phone, branchId, baseSalary);
    }
    @Override public EmployeeRole role() { return EmployeeRole.MANAGER; }
    @Override public BigDecimal bonusRate() { return new BigDecimal("0.03"); }
}
