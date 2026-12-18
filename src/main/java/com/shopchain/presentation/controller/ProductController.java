package com.shopchain.presentation.controller;

import com.shopchain.application.dto.ProductDto;
import com.shopchain.application.usecase.ProductUseCase;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.presentation.mapper.Mapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProductController {
    private final ProductUseCase useCase;
    public ProductController(ProductUseCase useCase) { this.useCase = useCase; }

    public List<ProductDto> list() throws ShopException { return useCase.findAll().stream().map(Mapper::toDto).toList(); }
    public void save(ProductDto dto) throws ShopException { useCase.save(Mapper.toEntity(dto)); }
    public void delete(long id) throws ShopException { useCase.delete(id); }
    public Map<Long, String> names() throws ShopException {
        Map<Long, String> m = new LinkedHashMap<>();
        for (var p : list()) m.put(p.id(), p.name());
        return m;
    }
}
