package com.shopchain.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record DashboardDto(BigDecimal totalRevenue, BigDecimal todayRevenue, BigDecimal averageCheck,
                           int salesCount, int customersCount, int lowStockCount,
                           Map<LocalDate, BigDecimal> dailyRevenue,
                           Map<String, BigDecimal> revenueByBranch,
                           Map<String, Integer> topProducts) { }
