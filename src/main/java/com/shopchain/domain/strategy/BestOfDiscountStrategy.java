package com.shopchain.domain.strategy;

import com.shopchain.domain.entity.Customer;
import java.math.BigDecimal;
import java.util.List;

/** Бірнеше стратегияның ішінен клиентке ең тиімдісін таңдайды (композиция). */
public class BestOfDiscountStrategy implements DiscountStrategy {
    private final List<DiscountStrategy> strategies;
    public BestOfDiscountStrategy(DiscountStrategy... strategies) { this.strategies = List.of(strategies); }

    @Override public BigDecimal rate(Customer customer, BigDecimal subtotal) {
        return strategies.stream().map(s -> s.rate(customer, subtotal)).reduce(BigDecimal.ZERO, BigDecimal::max);
    }
}
