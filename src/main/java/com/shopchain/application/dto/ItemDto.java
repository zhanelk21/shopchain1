package com.shopchain.application.dto;

import java.math.BigDecimal;

public record ItemDto(String productName, int quantity, BigDecimal unitPrice, BigDecimal total) { }
