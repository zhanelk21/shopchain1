package com.shopchain.application.dto;

import com.shopchain.domain.entity.ProductType;
import java.math.BigDecimal;

public record ProductDto(Long id, String sku, String name, ProductType type, BigDecimal price,
                         BigDecimal currentPrice, String extra, String description) { }
