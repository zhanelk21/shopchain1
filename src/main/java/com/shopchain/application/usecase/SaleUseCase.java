package com.shopchain.application.usecase;

import com.shopchain.application.dto.CheckoutRequest;
import com.shopchain.domain.entity.Sale;
import com.shopchain.domain.exception.ShopException;
import java.math.BigDecimal;
import java.util.List;

public interface SaleUseCase {
    List<Sale> findAll() throws ShopException;
    Sale checkout(CheckoutRequest request) throws ShopException;
    BigDecimal discountRate(Long customerId, BigDecimal subtotal) throws ShopException;
}
