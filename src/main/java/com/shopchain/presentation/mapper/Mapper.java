package com.shopchain.presentation.mapper;

import com.shopchain.application.dto.*;
import com.shopchain.domain.entity.*;
import com.shopchain.domain.exception.ValidationException;
import com.shopchain.domain.factory.EmployeeFactory;
import com.shopchain.domain.factory.ProductFactory;
import java.util.Map;

/** Interface Adapters: Entity ↔ DTO түрлендіру. */
public final class Mapper {
    private Mapper() { }

    public static BranchDto toDto(Branch b) { return new BranchDto(b.getId(), b.getName(), b.getCity(), b.getAddress(), b.getPhone()); }
    public static Branch toEntity(BranchDto d) { return new Branch(d.id(), d.name(), d.city(), d.address(), d.phone()); }

    public static ProductDto toDto(Product p) {
        return new ProductDto(p.getId(), p.getSku(), p.getName(), p.type(), p.getPrice(), p.currentPrice(), p.extraValue(), p.describe());
    }
    public static Product toEntity(ProductDto d) throws ValidationException {
        try {
            Product p = ProductFactory.create(d.type(), d.sku(), d.name(), d.price(), d.extra());
            p.setId(d.id());
            return p;
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage(), e);
        }
    }

    public static EmployeeDto toDto(Employee e, Map<Long, String> branchNames) {
        return new EmployeeDto(e.getId(), e.getFullName(), e.getPhone(), e.role(), e.getBranchId(),
                branchNames.getOrDefault(e.getBranchId(), "—"), e.getBaseSalary(), e.bonusRate());
    }
    public static Employee toEntity(EmployeeDto d) {
        Employee e = EmployeeFactory.create(d.role(), d.fullName(), d.phone(), d.branchId(), d.baseSalary());
        e.setId(d.id());
        return e;
    }

    public static CustomerDto toDto(Customer c) {
        return new CustomerDto(c.getId(), c.getFullName(), c.getPhone(), c.getCardNumber(), c.getPoints(), c.tier().title());
    }
    public static Customer toEntity(CustomerDto d) {
        Customer c = new Customer(d.fullName(), d.phone(), d.cardNumber(), d.points());
        c.setId(d.id());
        return c;
    }

    public static StockDto toDto(StockItem s, Map<Long, String> branches, Map<Long, String> products) {
        return new StockDto(s.getBranchId(), branches.getOrDefault(s.getBranchId(), "—"), s.getProductId(),
                products.getOrDefault(s.getProductId(), "—"), s.getQuantity(), s.getMinLevel(), s.isLow());
    }

    public static SaleDto toDto(Sale s, Map<Long, String> branches, Map<Long, String> employees, Map<Long, String> customers) {
        var items = s.getItems().stream()
                .map(i -> new ItemDto(i.getProductName(), i.getQuantity(), i.getUnitPrice(), i.lineTotal())).toList();
        return new SaleDto(s.getId(), s.getDateTime(), branches.getOrDefault(s.getBranchId(), "—"),
                employees.getOrDefault(s.getEmployeeId(), "—"),
                s.getCustomerId() == null ? "Қонақ" : customers.getOrDefault(s.getCustomerId(), "—"),
                s.getPayment(), s.subtotal(), s.getDiscountRate(), s.total(), items);
    }
}
