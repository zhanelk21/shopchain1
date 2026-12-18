package com.shopchain.infrastructure.repository;

import com.shopchain.domain.entity.Branch;
import com.shopchain.domain.repository.BranchRepository;
import com.shopchain.infrastructure.datasource.DatabaseConfig;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcBranchRepository extends AbstractJdbcRepository<Branch> implements BranchRepository {
    public JdbcBranchRepository(DatabaseConfig db) { super(db); }
    @Override protected String table() { return "branches"; }
    @Override protected String[] columns() { return new String[]{"name", "city", "address", "phone"}; }
    @Override protected Object[] values(Branch b) { return new Object[]{b.getName(), b.getCity(), b.getAddress(), b.getPhone()}; }
    @Override protected Branch map(ResultSet rs) throws SQLException {
        return new Branch(rs.getLong("id"), rs.getString("name"), rs.getString("city"),
                rs.getString("address"), rs.getString("phone"));
    }
}
