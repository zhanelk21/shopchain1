package com.shopchain.presentation.controller;

import com.shopchain.application.dto.CustomerDto;
import com.shopchain.application.usecase.CustomerUseCase;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.presentation.mapper.Mapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CustomerController {
    private final CustomerUseCase useCase;
    public CustomerController(CustomerUseCase useCase) { this.useCase = useCase; }

    public List<CustomerDto> list() throws ShopException { return useCase.findAll().stream().map(Mapper::toDto).toList(); }
    public void save(CustomerDto dto) throws ShopException { useCase.save(Mapper.toEntity(dto)); }
    public void delete(long id) throws ShopException { useCase.delete(id); }
    public Map<Long, String> names() throws ShopException {
        Map<Long, String> m = new LinkedHashMap<>();
        for (var c : list()) m.put(c.id(), c.fullName());
        return m;
    }
}
