package com.shopchain.domain.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Қызметкер: лауазымға қарай бонус пайызы әртүрлі (полиморфизм). */
public abstract class Employee extends Person {
    private Long branchId;
    private BigDecimal baseSalary;

    protected Employee(String fullName, String phone, Long branchId, BigDecimal baseSalary) {
        super(fullName, phone);
        this.branchId = branchId; this.baseSalary = baseSalary;
    }
    public abstract EmployeeRole role();
    public abstract BigDecimal bonusRate();

    /** Жалақы = негізгі жалақы + сатылым сомасының бонус үлесі. */
    public BigDecimal calculateSalary(BigDecimal salesTotal) {
        return baseSalary.add(salesTotal.multiply(bonusRate())).setScale(0, RoundingMode.HALF_UP);
    }
    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }
    public BigDecimal getBaseSalary() { return baseSalary; }
    public void setBaseSalary(BigDecimal baseSalary) { this.baseSalary = baseSalary; }
}
