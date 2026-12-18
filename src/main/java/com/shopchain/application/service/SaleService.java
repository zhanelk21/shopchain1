package com.shopchain.application.service;

import com.shopchain.application.dto.CartLine;
import com.shopchain.application.dto.CheckoutRequest;
import com.shopchain.application.usecase.SaleUseCase;
import com.shopchain.domain.entity.*;
import com.shopchain.domain.exception.NotFoundException;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.domain.exception.ValidationException;
import com.shopchain.domain.repository.CustomerRepository;
import com.shopchain.domain.repository.ProductRepository;
import com.shopchain.domain.repository.SaleRepository;
import com.shopchain.domain.strategy.DiscountStrategy;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class SaleService implements SaleUseCase {
    private final SaleRepository sales;
    private final ProductRepository products;
    private final CustomerRepository customers;
    private final DiscountStrategy discount;

    public SaleService(SaleRepository sales, ProductRepository products,
                       CustomerRepository customers, DiscountStrategy discount) {
        this.sales = sales; this.products = products; this.customers = customers; this.discount = discount;
    }

    @Override public List<Sale> findAll() throws ShopException { return sales.findAll(); }

    @Override public BigDecimal discountRate(Long customerId, BigDecimal subtotal) throws ShopException {
        return discount.rate(loadCustomer(customerId), subtotal);
    }

    @Override public Sale checkout(CheckoutRequest req) throws ShopException {
        if (req.lines() == null || req.lines().isEmpty()) throw new ValidationException("Себет бос");
        Sale sale = new Sale();
        sale.setBranchId(req.branchId());
        sale.setEmployeeId(req.employeeId());
        sale.setCustomerId(req.customerId());
        sale.setPayment(req.payment());
        for (CartLine line : req.lines()) {
            if (line.quantity() <= 0) throw new ValidationException("Тауар саны нөлден үлкен болуы керек");
            Product p = products.findById(line.productId())
                    .orElseThrow(() -> new NotFoundException("Тауар табылмады: №" + line.productId()));
            sale.addItem(new SaleItem(p.getId(), p.getName(), line.quantity(), p.currentPrice()));
        }
        Customer customer = loadCustomer(req.customerId());
        sale.setDiscountRate(discount.rate(customer, sale.subtotal()));
        Sale saved = sales.checkout(sale);
        if (customer != null) {                       // әр 100 ₸ үшін 1 ұпай
            customer.addPoints(sale.total().divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN).intValue());
            customers.save(customer);
        }
        return saved;
    }

    private Customer loadCustomer(Long id) throws ShopException {
        return id == null ? null : customers.findById(id).orElse(null);
    }
}
