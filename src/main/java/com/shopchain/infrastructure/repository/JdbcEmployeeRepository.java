package com.shopchain.infrastructure.repository;

import com.shopchain.domain.entity.Employee;
import com.shopchain.domain.entity.EmployeeRole;
import com.shopchain.domain.factory.EmployeeFactory;
import com.shopchain.domain.repository.EmployeeRepository;
import com.shopchain.infrastructure.datasource.DatabaseConfig;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcEmployeeRepository extends AbstractJdbcRepository<Employee> implements EmployeeRepository {
    public JdbcEmployeeRepository(DatabaseConfig db) { super(db); }
    @Override protected String table() { return "employees"; }
    @Override protected String[] columns() { return new String[]{"full_name", "phone", "emp_role", "branch_id", "base_salary"}; }
    @Override protected Object[] values(Employee e) {
        return new Object[]{e.getFullName(), e.getPhone(), e.role(), e.getBranchId(), e.getBaseSalary()};
    }
    @Override protected Employee map(ResultSet rs) throws SQLException {
        Employee e = EmployeeFactory.create(EmployeeRole.valueOf(rs.getString("emp_role")), rs.getString("full_name"),
                rs.getString("phone"), rs.getLong("branch_id"), rs.getBigDecimal("base_salary"));
        e.setId(rs.getLong("id"));
        return e;
    }
}
