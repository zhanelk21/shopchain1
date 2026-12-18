package com.shopchain.application.dto;

import com.shopchain.domain.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleDto(Long id, LocalDateTime dateTime, String branchName, String employeeName, String customerName,
                      PaymentMethod payment, BigDecimal subtotal, BigDecimal discountRate, BigDecimal total,
                      List<ItemDto> items) { }
