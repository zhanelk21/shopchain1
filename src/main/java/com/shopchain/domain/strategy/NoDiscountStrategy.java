package com.shopchain.domain.strategy;

import com.shopchain.domain.entity.Customer;
import java.math.BigDecimal;

public class NoDiscountStrategy implements DiscountStrategy {
    @Override public BigDecimal rate(Customer customer, BigDecimal subtotal) { return BigDecimal.ZERO; }
}
