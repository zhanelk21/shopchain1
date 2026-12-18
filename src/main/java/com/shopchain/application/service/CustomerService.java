package com.shopchain.application.service;

import com.shopchain.application.usecase.CustomerUseCase;
import com.shopchain.domain.entity.Customer;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.domain.repository.CustomerRepository;

public class CustomerService extends AbstractCrudService<Customer> implements CustomerUseCase {
    public CustomerService(CustomerRepository repository) { super(repository); }

    @Override protected void validate(Customer c) throws ShopException {
        Validator.requireText(c.getFullName(), "Аты-жөні");
        Validator.requireText(c.getCardNumber(), "Карта нөмірі");
    }
}
