package com.shopchain.infrastructure.datasource;

import com.shopchain.domain.exception.RepositoryException;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** JDBC-мен жұмыс істеудің қайталанатын кодын (PreparedStatement, try-with-resources) бір жерге жинайды. */
public final class JdbcTemplate {
    private final DatabaseConfig db;

    public JdbcTemplate(DatabaseConfig db) { this.db = db; }

    public <R> List<R> query(String sql, RowMapper<R> mapper, Object... params) throws RepositoryException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<R> result = new ArrayList<>();
                while (rs.next()) result.add(mapper.map(rs));
                return result;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    public int update(String sql, Object... params) throws RepositoryException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** INSERT орындап, жасалған автоинкремент кілтін қайтарады. */
    public long insert(String sql, Object... params) throws RepositoryException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : -1;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    public static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p instanceof LocalDateTime t) ps.setTimestamp(i + 1, Timestamp.valueOf(t));
            else if (p instanceof LocalDate d) ps.setDate(i + 1, Date.valueOf(d));
            else if (p instanceof Enum<?> e) ps.setString(i + 1, e.name());
            else ps.setObject(i + 1, p);
        }
    }

    public static RepositoryException translate(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        return switch (state) {
            case "23503", "23506" -> new RepositoryException("Бұл жазба басқа деректермен байланысты, өзгертуге/жоюға болмайды", e);
            case "23505" -> new RepositoryException("Мұндай мән бұрын тіркелген (қайталану)", e);
            default -> new RepositoryException("Дерекқор қатесі: " + e.getMessage(), e);
        };
    }
}
