package com.shopchain.presentation.controller;

import com.shopchain.application.dto.DashboardDto;
import com.shopchain.application.dto.SaleDto;
import com.shopchain.application.dto.StockDto;
import com.shopchain.application.usecase.ReportUseCase;
import com.shopchain.domain.exception.ShopException;
import java.util.List;

public class DashboardController {
    public record Snapshot(DashboardDto stats, List<SaleDto> recentSales, List<StockDto> lowStock) { }

    private final ReportUseCase reports;
    private final SaleController sales;
    private final StockController stock;

    public DashboardController(ReportUseCase reports, SaleController sales, StockController stock) {
        this.reports = reports; this.sales = sales; this.stock = stock;
    }
    public Snapshot load() throws ShopException {
        List<SaleDto> all = sales.list();
        return new Snapshot(reports.dashboard(), all.subList(0, Math.min(6, all.size())), stock.lowStock());
    }
}
