package com.shopchain.infrastructure.datasource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/** Singleton паттерні: дерекқор параметрлерін db.properties файлынан оқиды және байланыс береді. */
public final class DatabaseConfig {
    private static DatabaseConfig instance;
    private final String url, user, password;

    private DatabaseConfig() {
        Properties p = new Properties();
        try (InputStream in = DatabaseConfig.class.getResourceAsStream("/db.properties")) {
            if (in == null) throw new IllegalStateException("db.properties файлы табылмады");
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("db.properties оқу қатесі", e);
        }
        url = System.getProperty("shopchain.db.url", p.getProperty("db.url"));
        user = p.getProperty("db.user", "sa");
        password = p.getProperty("db.password", "");
    }

    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) instance = new DatabaseConfig();
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** schema.sql ішіндегі кестелерді жасайды. */
    public void initSchema() throws SQLException, IOException {
        try (InputStream in = DatabaseConfig.class.getResourceAsStream("/schema.sql")) {
            if (in == null) throw new IOException("schema.sql файлы табылмады");
            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection c = getConnection(); Statement st = c.createStatement()) {
                for (String sql : script.split(";")) if (!sql.isBlank()) st.execute(sql);
            }
        }
    }
}
