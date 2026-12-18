package com.shopchain.domain.strategy;

import com.shopchain.domain.entity.Customer;
import java.math.BigDecimal;

/** Үлкен чекке (200 000 ₸ және жоғары) 2% жеңілдік. */
public class BulkDiscountStrategy implements DiscountStrategy {
    private static final BigDecimal THRESHOLD = new BigDecimal("200000");
    @Override public BigDecimal rate(Customer customer, BigDecimal subtotal) {
        return subtotal.compareTo(THRESHOLD) >= 0 ? new BigDecimal("0.02") : BigDecimal.ZERO;
    }
}
