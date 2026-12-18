package com.shopchain.domain.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Сатылым (чек). SaleItem-дермен композиция байланысында. */
public class Sale extends BaseEntity {
    private Long branchId, employeeId, customerId;
    private LocalDateTime dateTime = LocalDateTime.now();
    private PaymentMethod payment = PaymentMethod.CASH;
    private BigDecimal discountRate = BigDecimal.ZERO;
    private final List<SaleItem> items = new ArrayList<>();

    public void addItem(SaleItem item) { items.add(item); }
    public List<SaleItem> getItems() { return Collections.unmodifiableList(items); }

    public BigDecimal subtotal() {
        return items.stream().map(SaleItem::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal discountAmount() { return subtotal().multiply(discountRate).setScale(0, RoundingMode.HALF_UP); }
    public BigDecimal total() { return subtotal().subtract(discountAmount()); }

    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public PaymentMethod getPayment() { return payment; }
    public void setPayment(PaymentMethod payment) { this.payment = payment; }
    public BigDecimal getDiscountRate() { return discountRate; }
    public void setDiscountRate(BigDecimal discountRate) { this.discountRate = discountRate; }
}
