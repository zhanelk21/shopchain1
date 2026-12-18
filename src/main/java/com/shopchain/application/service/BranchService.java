package com.shopchain.application.service;

import com.shopchain.application.usecase.BranchUseCase;
import com.shopchain.domain.entity.Branch;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.domain.repository.BranchRepository;

public class BranchService extends AbstractCrudService<Branch> implements BranchUseCase {
    public BranchService(BranchRepository repository) { super(repository); }

    @Override protected void validate(Branch b) throws ShopException {
        Validator.requireText(b.getName(), "Атауы");
        Validator.requireText(b.getCity(), "Қала");
    }
}
