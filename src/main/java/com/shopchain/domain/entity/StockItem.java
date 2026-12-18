package com.shopchain.domain.entity;

/** Филиал қоймасындағы тауар қалдығы (филиал мен тауар арасындағы ассоциация). */
public class StockItem {
    private final Long branchId, productId;
    private int quantity, minLevel;

    public StockItem(Long branchId, Long productId, int quantity, int minLevel) {
        this.branchId = branchId; this.productId = productId;
        this.quantity = quantity; this.minLevel = minLevel;
    }
    public Long getBranchId() { return branchId; }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getMinLevel() { return minLevel; }
    public void setMinLevel(int minLevel) { this.minLevel = minLevel; }
    public boolean isLow() { return quantity <= minLevel; }
}
