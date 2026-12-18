package com.shopchain.presentation.ui.panels;

import com.shopchain.application.dto.SaleDto;
import com.shopchain.presentation.controller.*;
import com.shopchain.presentation.ui.components.Badge;
import com.shopchain.presentation.ui.dialogs.Dialogs;
import com.shopchain.presentation.ui.dialogs.ReceiptDialog;
import com.shopchain.presentation.ui.dialogs.SaleDialog;
import com.shopchain.presentation.ui.util.AsyncRunner;
import com.shopchain.presentation.ui.util.Fmt;
import java.util.List;
import javax.swing.SwingUtilities;

public class SalesPanel extends CrudPanel<SaleDto> {
    private final SaleController sales;
    private final BranchController branches;
    private final EmployeeController employees;
    private final CustomerController customers;
    private final ProductController products;
    private final StockController stock;

    public SalesPanel(SaleController sales, BranchController branches, EmployeeController employees,
                      CustomerController customers, ProductController products, StockController stock) {
        super("Сатылымдар", "Барлық филиалдардағы чектер тарихы",
                new String[]{"№", "Күні", "Филиал", "Кассир", "Клиент", "Төлем", "Жеңілдік", "Сома"},
                s -> new Object[]{"#" + s.id(), s.dateTime(), s.branchName(), s.employeeName(), s.customerName(),
                        new Badge(s.payment().title(), kind(s)), Fmt.percent(s.discountRate()), s.total()},
                "Жаңа сатылым");
        this.sales = sales; this.branches = branches; this.employees = employees;
        this.customers = customers; this.products = products; this.stock = stock;
    }
    private static Badge.Kind kind(SaleDto s) {
        return switch (s.payment()) { case CASH -> Badge.Kind.GREEN; case CARD -> Badge.Kind.BLUE; case TRANSFER -> Badge.Kind.PURPLE; };
    }
    @Override protected List<SaleDto> load() throws Exception { return sales.list(); }
    @Override protected boolean canDelete() { return false; }
    @Override protected String editLabel() { return "Чекті қарау"; }
    @Override protected void onEdit(SaleDto s) { new ReceiptDialog(SwingUtilities.getWindowAncestor(this), s).showCentered(); }

    @Override protected void onAdd() {
        AsyncRunner.run(() -> new SaleDialog.PosData(branches.list(),
                        employees.list().stream().filter(e -> e.role() == com.shopchain.domain.entity.EmployeeRole.CASHIER).toList(),
                        customers.list(), products.list(), stock.list()),
                data -> {
                    new SaleDialog(SwingUtilities.getWindowAncestor(this), sales, data).showCentered();
                    reload();
                },
                ex -> Dialogs.error(this, String.valueOf(ex.getMessage())));
    }
}
