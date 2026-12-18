package com.shopchain.application.dto;

import com.shopchain.domain.entity.PaymentMethod;
import java.util.List;

public record CheckoutRequest(long branchId, long employeeId, Long customerId,
                              PaymentMethod payment, List<CartLine> lines) { }
