package com.shopchain;

import com.shopchain.application.service.*;
import com.shopchain.domain.repository.*;
import com.shopchain.domain.strategy.*;
import com.shopchain.infrastructure.datasource.DatabaseConfig;
import com.shopchain.infrastructure.datasource.DataSeeder;
import com.shopchain.infrastructure.repository.*;
import com.shopchain.presentation.controller.*;

/** Composition root: барлық қабаттарды (Infrastructure → Application → Presentation) бір жерде байланыстырады. */
public final class AppContext {
    public final BranchController branches;
    public final ProductController products;
    public final EmployeeController employees;
    public final CustomerController customers;
    public final StockController stock;
    public final SaleController sales;
    public final DashboardController dashboard;

    public AppContext(DatabaseConfig db) {
        BranchRepository branchRepo = new JdbcBranchRepository(db);
        ProductRepository productRepo = new JdbcProductRepository(db);
        EmployeeRepository employeeRepo = new JdbcEmployeeRepository(db);
        CustomerRepository customerRepo = new JdbcCustomerRepository(db);
        StockRepository stockRepo = new JdbcStockRepository(db);
        SaleRepository saleRepo = new JdbcSaleRepository(db);

        DiscountStrategy discount = new BestOfDiscountStrategy(new LoyaltyDiscountStrategy(), new BulkDiscountStrategy());
        var stockService = new StockService(stockRepo);
        var saleService = new SaleService(saleRepo, productRepo, customerRepo, discount);
        var reportService = new ReportService(saleRepo, branchRepo, customerRepo, stockRepo);

        branches = new BranchController(new BranchService(branchRepo));
        products = new ProductController(new ProductService(productRepo));
        employees = new EmployeeController(new EmployeeService(employeeRepo), branches);
        customers = new CustomerController(new CustomerService(customerRepo));
        stock = new StockController(stockService, branches, products);
        sales = new SaleController(saleService, branches, employees, customers);
        dashboard = new DashboardController(reportService, sales, stock);
    }

    /** Дерекқорды дайындап, контекстті қайтарады. */
    public static AppContext start() throws Exception {
        DatabaseConfig db = DatabaseConfig.getInstance();
        db.initSchema();
        new DataSeeder(db).seedIfEmpty();
        return new AppContext(db);
    }
}
