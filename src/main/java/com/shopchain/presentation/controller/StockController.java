package com.shopchain.presentation.controller;

import com.shopchain.application.dto.StockDto;
import com.shopchain.application.usecase.StockUseCase;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.presentation.mapper.Mapper;
import java.util.List;
import java.util.Map;

public class StockController {
    private final StockUseCase useCase;
    private final BranchController branches;
    private final ProductController products;

    public StockController(StockUseCase useCase, BranchController branches, ProductController products) {
        this.useCase = useCase; this.branches = branches; this.products = products;
    }
    public List<StockDto> list() throws ShopException { return map(useCase.findAll()); }
    public List<StockDto> lowStock() throws ShopException { return map(useCase.lowStock()); }
    public void receive(long branchId, long productId, int amount) throws ShopException { useCase.receive(branchId, productId, amount); }
    public void setLevels(long branchId, long productId, int qty, int min) throws ShopException { useCase.setLevels(branchId, productId, qty, min); }

    private List<StockDto> map(List<com.shopchain.domain.entity.StockItem> items) throws ShopException {
        Map<Long, String> b = branches.names(), p = products.names();
        return items.stream().map(s -> Mapper.toDto(s, b, p)).toList();
    }
}
