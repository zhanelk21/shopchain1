package com.shopchain.presentation.controller;

import com.shopchain.application.dto.CheckoutRequest;
import com.shopchain.application.dto.SaleDto;
import com.shopchain.application.usecase.SaleUseCase;
import com.shopchain.domain.entity.Sale;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.presentation.mapper.Mapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class SaleController {
    private final SaleUseCase useCase;
    private final BranchController branches;
    private final EmployeeController employees;
    private final CustomerController customers;

    public SaleController(SaleUseCase useCase, BranchController branches, EmployeeController employees, CustomerController customers) {
        this.useCase = useCase; this.branches = branches; this.employees = employees; this.customers = customers;
    }
    public List<SaleDto> list() throws ShopException {
        Map<Long, String> b = branches.names(), e = employees.names(), c = customers.names();
        return useCase.findAll().stream().map(s -> Mapper.toDto(s, b, e, c)).toList();
    }
    public SaleDto checkout(CheckoutRequest request) throws ShopException {
        Sale sale = useCase.checkout(request);
        return Mapper.toDto(sale, branches.names(), employees.names(), customers.names());
    }
    public BigDecimal discountRate(Long customerId, BigDecimal subtotal) throws ShopException {
        return useCase.discountRate(customerId, subtotal);
    }
}
