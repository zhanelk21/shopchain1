package com.shopchain.infrastructure.repository;

import com.shopchain.domain.entity.StockItem;
import com.shopchain.domain.exception.RepositoryException;
import com.shopchain.domain.repository.StockRepository;
import com.shopchain.infrastructure.datasource.DatabaseConfig;
import com.shopchain.infrastructure.datasource.JdbcTemplate;
import com.shopchain.infrastructure.datasource.RowMapper;
import java.util.List;
import java.util.Optional;

public class JdbcStockRepository implements StockRepository {
    private final JdbcTemplate jdbc;
    private static final RowMapper<StockItem> MAPPER = rs -> new StockItem(
            rs.getLong("branch_id"), rs.getLong("product_id"), rs.getInt("quantity"), rs.getInt("min_level"));

    public JdbcStockRepository(DatabaseConfig db) { this.jdbc = new JdbcTemplate(db); }

    @Override public List<StockItem> findAll() throws RepositoryException {
        return jdbc.query("SELECT * FROM stock ORDER BY branch_id, product_id", MAPPER);
    }
    @Override public Optional<StockItem> find(long branchId, long productId) throws RepositoryException {
        return jdbc.query("SELECT * FROM stock WHERE branch_id=? AND product_id=?", MAPPER, branchId, productId)
                .stream().findFirst();
    }
    @Override public void save(StockItem s) throws RepositoryException {
        jdbc.update("MERGE INTO stock (branch_id, product_id, quantity, min_level) KEY (branch_id, product_id) VALUES (?,?,?,?)",
                s.getBranchId(), s.getProductId(), s.getQuantity(), s.getMinLevel());
    }
}
