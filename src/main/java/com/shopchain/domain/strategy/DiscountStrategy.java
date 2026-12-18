package com.shopchain.domain.strategy;

import com.shopchain.domain.entity.Customer;
import java.math.BigDecimal;

/** Strategy паттерні: жеңілдікті есептеу алгоритмі ауыстырылатын болады. */
public interface DiscountStrategy {
    /** @return жеңілдік үлесі, мысалы 0.05 = 5% */
    BigDecimal rate(Customer customer, BigDecimal subtotal);
}
