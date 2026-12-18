package com.shopchain.presentation.controller;

import com.shopchain.application.dto.EmployeeDto;
import com.shopchain.application.usecase.EmployeeUseCase;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.presentation.mapper.Mapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EmployeeController {
    private final EmployeeUseCase useCase;
    private final BranchController branches;
    public EmployeeController(EmployeeUseCase useCase, BranchController branches) { this.useCase = useCase; this.branches = branches; }

    public List<EmployeeDto> list() throws ShopException {
        Map<Long, String> names = branches.names();
        return useCase.findAll().stream().map(e -> Mapper.toDto(e, names)).toList();
    }
    public void save(EmployeeDto dto) throws ShopException { useCase.save(Mapper.toEntity(dto)); }
    public void delete(long id) throws ShopException { useCase.delete(id); }
    public Map<Long, String> names() throws ShopException {
        Map<Long, String> m = new LinkedHashMap<>();
        for (var e : list()) m.put(e.id(), e.fullName());
        return m;
    }
}
