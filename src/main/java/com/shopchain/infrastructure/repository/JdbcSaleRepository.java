package com.shopchain.infrastructure.repository;

import com.shopchain.domain.entity.PaymentMethod;
import com.shopchain.domain.entity.Sale;
import com.shopchain.domain.entity.SaleItem;
import com.shopchain.domain.exception.InsufficientStockException;
import com.shopchain.domain.exception.RepositoryException;
import com.shopchain.domain.exception.ShopException;
import com.shopchain.domain.repository.SaleRepository;
import com.shopchain.infrastructure.datasource.DatabaseConfig;
import com.shopchain.infrastructure.datasource.JdbcTemplate;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcSaleRepository implements SaleRepository {
    private final DatabaseConfig db;
    private final JdbcTemplate jdbc;

    private record ItemRow(long saleId, SaleItem item) { }

    public JdbcSaleRepository(DatabaseConfig db) { this.db = db; this.jdbc = new JdbcTemplate(db); }

    @Override public List<Sale> findAll() throws RepositoryException {
        Map<Long, Sale> byId = new LinkedHashMap<>();
        for (Sale s : jdbc.query("SELECT * FROM sales ORDER BY sale_date DESC, id DESC", rs -> {
            Sale s = new Sale();
            s.setId(rs.getLong("id"));
            s.setBranchId(rs.getLong("branch_id"));
            s.setEmployeeId(rs.getLong("employee_id"));
            long cid = rs.getLong("customer_id");
            s.setCustomerId(rs.wasNull() ? null : cid);
            s.setDateTime(rs.getTimestamp("sale_date").toLocalDateTime());
            s.setPayment(PaymentMethod.valueOf(rs.getString("payment")));
            s.setDiscountRate(rs.getBigDecimal("discount_rate"));
            return s;
        })) byId.put(s.getId(), s);

        for (ItemRow row : jdbc.query("SELECT * FROM sale_items ORDER BY id", rs -> new ItemRow(rs.getLong("sale_id"),
                new SaleItem(rs.getLong("product_id"), rs.getString("product_name"),
                        rs.getInt("quantity"), rs.getBigDecimal("unit_price"))))) {
            Sale s = byId.get(row.saleId());
            if (s != null) s.addItem(row.item());
        }
        return List.copyOf(byId.values());
    }

    @Override public Sale checkout(Sale sale) throws ShopException {
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO sales (branch_id, employee_id, customer_id, sale_date, payment, discount_rate) VALUES (?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    JdbcTemplate.bind(ps, sale.getBranchId(), sale.getEmployeeId(), sale.getCustomerId(),
                            sale.getDateTime(), sale.getPayment(), sale.getDiscountRate());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) { keys.next(); sale.setId(keys.getLong(1)); }
                }
                for (SaleItem item : sale.getItems()) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO sale_items (sale_id, product_id, product_name, quantity, unit_price) VALUES (?,?,?,?,?)")) {
                        JdbcTemplate.bind(ps, sale.getId(), item.getProductId(), item.getProductName(),
                                item.getQuantity(), item.getUnitPrice());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE stock SET quantity = quantity - ? WHERE branch_id=? AND product_id=? AND quantity >= ?")) {
                        JdbcTemplate.bind(ps, item.getQuantity(), sale.getBranchId(), item.getProductId(), item.getQuantity());
                        if (ps.executeUpdate() == 0) throw new InsufficientStockException(item.getProductName());
                    }
                }
                c.commit();
                return sale;
            } catch (SQLException | ShopException e) {
                c.rollback();                       // қате болса барлық өзгерісті қайтарамыз
                throw e;
            }
        } catch (SQLException e) {
            throw JdbcTemplate.translate(e);
        }
    }
}
