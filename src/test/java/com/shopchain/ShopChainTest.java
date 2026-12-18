package com.shopchain;

import static org.junit.jupiter.api.Assertions.*;

import com.shopchain.application.dto.*;
import com.shopchain.domain.entity.*;
import com.shopchain.domain.exception.*;
import com.shopchain.infrastructure.datasource.DatabaseConfig;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Қабаттар бойынша (Controller → UseCase → Repository → H2) интеграциялық тесттер. */
class ShopChainTest {
    private static AppContext ctx;
    private static long branchId, cashierId, milkId, phoneId;

    @BeforeAll
    static void setUp() throws Exception {
        System.setProperty("shopchain.db.url", "jdbc:h2:mem:shoptest;DB_CLOSE_DELAY=-1");
        DatabaseConfig db = DatabaseConfig.getInstance();
        db.initSchema();
        ctx = new AppContext(db);
        ctx.branches.save(new BranchDto(null, "Тест филиалы", "Алматы", "Абай 1", "+7 700 000 00 00"));
        branchId = ctx.branches.list().get(0).id();
        ctx.employees.save(new EmployeeDto(null, "Тест Кассир", "", EmployeeRole.CASHIER, branchId, null, new BigDecimal("200000"), null));
        cashierId = ctx.employees.list().get(0).id();
        ctx.products.save(new ProductDto(null, "T-MILK", "Сүт", ProductType.FOOD, new BigDecimal("500"), null,
                LocalDate.now().plusDays(1).toString(), null));
        ctx.products.save(new ProductDto(null, "T-PHONE", "Телефон", ProductType.ELECTRONICS, new BigDecimal("100000"), null, "12", null));
        for (ProductDto p : ctx.products.list()) {
            if (p.sku().equals("T-MILK")) milkId = p.id(); else phoneId = p.id();
        }
        ctx.stock.receive(branchId, milkId, 10);
        ctx.stock.receive(branchId, phoneId, 3);
    }

    @Test void polymorphismProductPrice() throws Exception {
        ProductDto milk = ctx.products.list().stream().filter(p -> p.sku().equals("T-MILK")).findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("400").compareTo(milk.currentPrice()), "Мерзімі таусылуға жақын тауарға 20% жеңілдік");
        ProductDto phone = ctx.products.list().stream().filter(p -> p.sku().equals("T-PHONE")).findFirst().orElseThrow();
        assertEquals(0, phone.price().compareTo(phone.currentPrice()));
        assertEquals("Кепілдік: 12 ай", phone.description());
    }

    @Test void polymorphismEmployeeSalary() {
        Employee cashier = new Cashier("A", "", 1L, new BigDecimal("200000"));
        Employee manager = new Manager("B", "", 1L, new BigDecimal("200000"));
        BigDecimal sales = new BigDecimal("1000000");
        assertEquals(0, new BigDecimal("210000").compareTo(cashier.calculateSalary(sales)));
        assertEquals(0, new BigDecimal("230000").compareTo(manager.calculateSalary(sales)));
    }

    @Test void loyaltyTiers() {
        assertEquals(LoyaltyTier.STANDARD, LoyaltyTier.forPoints(10));
        assertEquals(LoyaltyTier.SILVER, LoyaltyTier.forPoints(1500));
        assertEquals(LoyaltyTier.GOLD, LoyaltyTier.forPoints(9000));
    }

    @Test void duplicateSkuRejected() {
        assertThrows(ValidationException.class, () -> ctx.products.save(
                new ProductDto(null, "T-MILK", "Басқа", ProductType.CLOTHING, BigDecimal.TEN, null, "M", null)));
    }

    @Test void invalidExtraFieldRejected() {
        assertThrows(ValidationException.class, () -> ctx.products.save(
                new ProductDto(null, "T-BAD", "Нашар", ProductType.ELECTRONICS, BigDecimal.TEN, null, "abc", null)));
    }

    @Test void blankBranchNameRejected() {
        assertThrows(ValidationException.class, () -> ctx.branches.save(new BranchDto(null, " ", "Қала", "", "")));
    }

    @Test void customerCrudAndCheckoutFlow() throws Exception {
        ctx.customers.save(new CustomerDto(null, "Алтын Клиент", "", "T-CARD-1", 6000, null));
        CustomerDto customer = ctx.customers.list().stream().filter(c -> c.cardNumber().equals("T-CARD-1")).findFirst().orElseThrow();
        assertEquals("Алтын", customer.tier());

        SaleDto sale = ctx.sales.checkout(new CheckoutRequest(branchId, cashierId, customer.id(), PaymentMethod.CARD,
                List.of(new CartLine(phoneId, 1))));
        assertEquals(0, new BigDecimal("100000").compareTo(sale.subtotal()));
        assertEquals(0, new BigDecimal("0.07").compareTo(sale.discountRate()));
        assertEquals(0, new BigDecimal("93000").compareTo(sale.total()));

        StockDto left = ctx.stock.list().stream().filter(s -> s.productId() == phoneId).findFirst().orElseThrow();
        assertEquals(2, left.quantity());
        CustomerDto after = ctx.customers.list().stream().filter(c -> c.cardNumber().equals("T-CARD-1")).findFirst().orElseThrow();
        assertEquals(6930, after.points(), "Әр 100 ₸ үшін 1 ұпай");
    }

    @Test void checkoutRollsBackWhenStockInsufficient() throws Exception {
        int salesBefore = ctx.sales.list().size();
        assertThrows(InsufficientStockException.class, () -> ctx.sales.checkout(new CheckoutRequest(
                branchId, cashierId, null, PaymentMethod.CASH,
                List.of(new CartLine(milkId, 2), new CartLine(phoneId, 999)))));
        assertEquals(salesBefore, ctx.sales.list().size(), "Транзакция қайтарылуы керек");
        StockDto milk = ctx.stock.list().stream().filter(s -> s.productId() == milkId).findFirst().orElseThrow();
        assertEquals(10, milk.quantity());
    }

    @Test void deleteBranchWithEmployeesFails() {
        assertThrows(RepositoryException.class, () -> ctx.branches.delete(branchId));
    }

    @Test void dashboardAggregates() throws Exception {
        ctx.sales.checkout(new CheckoutRequest(branchId, cashierId, null, PaymentMethod.CASH, List.of(new CartLine(milkId, 1))));
        var snap = ctx.dashboard.load();
        assertTrue(snap.stats().salesCount() >= 1);
        assertEquals(14, snap.stats().dailyRevenue().size());
        assertFalse(snap.recentSales().isEmpty());
    }
}
