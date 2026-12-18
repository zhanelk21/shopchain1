package com.shopchain.application.service;

import com.shopchain.application.usecase.EmployeeUseCase;
import com.shopchain.domain.entity.Employee;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.domain.exception.ValidationException;
import com.shopchain.domain.repository.EmployeeRepository;

public class EmployeeService extends AbstractCrudService<Employee> implements EmployeeUseCase {
    public EmployeeService(EmployeeRepository repository) { super(repository); }

    @Override protected void validate(Employee e) throws ShopException {
        Validator.requireText(e.getFullName(), "Аты-жөні");
        if (e.getBranchId() == null) throw new ValidationException("Филиалды таңдаңыз");
        Validator.requireNotNegative(e.getBaseSalary(), "Жалақы");
    }
}
