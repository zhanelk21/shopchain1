package com.shopchain.infrastructure.repository;

import com.shopchain.domain.entity.Product;
import com.shopchain.domain.entity.ProductType;
import com.shopchain.domain.exception.RepositoryException;
import com.shopchain.domain.factory.ProductFactory;
import com.shopchain.domain.repository.ProductRepository;
import com.shopchain.infrastructure.datasource.DatabaseConfig;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcProductRepository extends AbstractJdbcRepository<Product> implements ProductRepository {
    public JdbcProductRepository(DatabaseConfig db) { super(db); }
    @Override protected String table() { return "products"; }
    @Override protected String[] columns() { return new String[]{"sku", "name", "product_type", "price", "extra"}; }
    @Override protected Object[] values(Product p) {
        return new Object[]{p.getSku(), p.getName(), p.type(), p.getPrice(), p.extraValue()};
    }
    @Override protected Product map(ResultSet rs) throws SQLException {
        Product p = ProductFactory.create(ProductType.valueOf(rs.getString("product_type")), rs.getString("sku"),
                rs.getString("name"), rs.getBigDecimal("price"), rs.getString("extra"));
        p.setId(rs.getLong("id"));
        return p;
    }
    @Override public Optional<Product> findBySku(String sku) throws RepositoryException {
        return query("SELECT * FROM products WHERE sku = ?", this::map, sku).stream().findFirst();
    }
}
