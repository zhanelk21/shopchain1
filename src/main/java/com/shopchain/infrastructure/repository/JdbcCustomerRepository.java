package com.shopchain.infrastructure.repository;

import com.shopchain.domain.entity.Customer;
import com.shopchain.domain.repository.CustomerRepository;
import com.shopchain.infrastructure.datasource.DatabaseConfig;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcCustomerRepository extends AbstractJdbcRepository<Customer> implements CustomerRepository {
    public JdbcCustomerRepository(DatabaseConfig db) { super(db); }
    @Override protected String table() { return "customers"; }
    @Override protected String[] columns() { return new String[]{"full_name", "phone", "card_number", "points"}; }
    @Override protected Object[] values(Customer c) {
        return new Object[]{c.getFullName(), c.getPhone(), c.getCardNumber(), c.getPoints()};
    }
    @Override protected Customer map(ResultSet rs) throws SQLException {
        Customer c = new Customer(rs.getString("full_name"), rs.getString("phone"),
                rs.getString("card_number"), rs.getInt("points"));
        c.setId(rs.getLong("id"));
        return c;
    }
}
