package com.shopchain.presentation.controller;

import com.shopchain.application.dto.BranchDto;
import com.shopchain.application.usecase.BranchUseCase;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.presentation.mapper.Mapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BranchController {
    private final BranchUseCase useCase;
    public BranchController(BranchUseCase useCase) { this.useCase = useCase; }

    public List<BranchDto> list() throws ShopException { return useCase.findAll().stream().map(Mapper::toDto).toList(); }
    public void save(BranchDto dto) throws ShopException { useCase.save(Mapper.toEntity(dto)); }
    public void delete(long id) throws ShopException { useCase.delete(id); }
    public Map<Long, String> names() throws ShopException {
        Map<Long, String> m = new LinkedHashMap<>();
        for (var b : list()) m.put(b.id(), b.name());
        return m;
    }
}
