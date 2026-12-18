package com.shopchain.domain.strategy;

import com.shopchain.domain.entity.Customer;
import java.math.BigDecimal;

/** Клиенттің адалдық деңгейіне қарай жеңілдік. */
public class LoyaltyDiscountStrategy implements DiscountStrategy {
    @Override public BigDecimal rate(Customer customer, BigDecimal subtotal) {
        return customer == null ? BigDecimal.ZERO : customer.tier().rate();
    }
}
