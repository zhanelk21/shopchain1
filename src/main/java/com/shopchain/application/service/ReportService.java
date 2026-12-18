package com.shopchain.application.service;

import com.shopchain.application.dto.DashboardDto;
import com.shopchain.application.usecase.ReportUseCase;
import com.shopchain.domain.entity.Branch;
import com.shopchain.domain.entity.Sale;
import com.shopchain.domain.entity.SaleItem;
import com.shopchain.domain.entity.StockItem;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.domain.repository.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** Басқару тақтасына арналған есептерді (агрегаттарды) есептейді. */
public class ReportService implements ReportUseCase {
    private static final int DAYS = 14;
    private final SaleRepository sales;
    private final BranchRepository branches;
    private final CustomerRepository customers;
    private final StockRepository stock;

    public ReportService(SaleRepository sales, BranchRepository branches,
                         CustomerRepository customers, StockRepository stock) {
        this.sales = sales; this.branches = branches; this.customers = customers; this.stock = stock;
    }

    @Override public DashboardDto dashboard() throws ShopException {
        List<Sale> all = sales.findAll();
        BigDecimal total = BigDecimal.ZERO, today = BigDecimal.ZERO;
        Map<LocalDate, BigDecimal> daily = new LinkedHashMap<>();
        LocalDate now = LocalDate.now();
        for (int i = DAYS - 1; i >= 0; i--) daily.put(now.minusDays(i), BigDecimal.ZERO);
        Map<Long, BigDecimal> byBranch = new HashMap<>();
        Map<String, Integer> byProduct = new HashMap<>();

        for (Sale s : all) {
            BigDecimal t = s.total();
            total = total.add(t);
            LocalDate d = s.getDateTime().toLocalDate();
            if (d.equals(now)) today = today.add(t);
            daily.computeIfPresent(d, (k, v) -> v.add(t));
            byBranch.merge(s.getBranchId(), t, BigDecimal::add);
            for (SaleItem i : s.getItems()) byProduct.merge(i.getProductName(), i.getQuantity(), Integer::sum);
        }
        Map<String, BigDecimal> branchNames = new LinkedHashMap<>();
        for (Branch b : branches.findAll())
            branchNames.put(b.getName(), byBranch.getOrDefault(b.getId(), BigDecimal.ZERO));

        Map<String, Integer> top = byProduct.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        BigDecimal avg = all.isEmpty() ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(all.size()), 0, RoundingMode.HALF_UP);
        int low = (int) stock.findAll().stream().filter(StockItem::isLow).count();
        return new DashboardDto(total, today, avg, all.size(), customers.findAll().size(), low, daily, branchNames, top);
    }
}
