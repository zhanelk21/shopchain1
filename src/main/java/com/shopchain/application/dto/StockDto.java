package com.shopchain.application.dto;

public record StockDto(Long branchId, String branchName, Long productId, String productName,
                       int quantity, int minLevel, boolean low) { }
