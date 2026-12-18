package com.shopchain.infrastructure.repository;

import com.shopchain.domain.entity.BaseEntity;
import com.shopchain.domain.exception.RepositoryException;
import com.shopchain.domain.repository.Repository;
import com.shopchain.infrastructure.datasource.DatabaseConfig;
import com.shopchain.infrastructure.datasource.JdbcTemplate;
import com.shopchain.infrastructure.datasource.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** Template Method: CRUD алгоритмі осында, кесте мен бағандарды ұрпақ класс анықтайды. */
public abstract class AbstractJdbcRepository<T extends BaseEntity> implements Repository<T> {
    protected final JdbcTemplate jdbc;

    protected AbstractJdbcRepository(DatabaseConfig db) { this.jdbc = new JdbcTemplate(db); }

    protected abstract String table();
    protected abstract String[] columns();
    protected abstract Object[] values(T entity);
    protected abstract T map(ResultSet rs) throws SQLException;

    @Override public List<T> findAll() throws RepositoryException {
        return jdbc.query("SELECT * FROM " + table() + " ORDER BY id", this::map);
    }
    @Override public Optional<T> findById(long id) throws RepositoryException {
        return jdbc.query("SELECT * FROM " + table() + " WHERE id = ?", this::map, id).stream().findFirst();
    }
    @Override public T save(T e) throws RepositoryException {
        String[] cols = columns();
        Object[] vals = values(e);
        if (e.isNew()) {
            String marks = String.join(",", Arrays.stream(cols).map(c -> "?").toList());
            e.setId(jdbc.insert("INSERT INTO " + table() + " (" + String.join(",", cols) + ") VALUES (" + marks + ")", vals));
        } else {
            String set = String.join(",", Arrays.stream(cols).map(c -> c + "=?").toList());
            Object[] params = Arrays.copyOf(vals, vals.length + 1);
            params[vals.length] = e.getId();
            jdbc.update("UPDATE " + table() + " SET " + set + " WHERE id=?", params);
        }
        return e;
    }
    @Override public void deleteById(long id) throws RepositoryException {
        jdbc.update("DELETE FROM " + table() + " WHERE id = ?", id);
    }
    protected <R> List<R> query(String sql, RowMapper<R> m, Object... p) throws RepositoryException {
        return jdbc.query(sql, m, p);
    }
}
