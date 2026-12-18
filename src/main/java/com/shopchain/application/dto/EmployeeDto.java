package com.shopchain.application.dto;

import com.shopchain.domain.entity.EmployeeRole;
import java.math.BigDecimal;

public record EmployeeDto(Long id, String fullName, String phone, EmployeeRole role, Long branchId,
                          String branchName, BigDecimal baseSalary, BigDecimal bonusRate) { }
