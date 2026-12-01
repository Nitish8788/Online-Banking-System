package com.bank.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Central place for JDBC connectivity.
 * Order of lookup: environment variable, then config.properties, then a local default.
 */
public final class DBConnection {
    private static final Properties PROPS = load();
    private static final String URL  = cfg("DB_URL",  "db.url",      "jdbc:mysql://localhost:3306/bankdb");
    private static final String USER = cfg("DB_USER", "db.user",     "root");
    private static final String PASS = cfg("DB_PASS", "db.password", "root");

    private DBConnection() { }

    public static Connection get() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) p.load(in);
        } catch (IOException ignored) {
            // fall back to defaults
        }
        return p;
    }

    private static String cfg(String envKey, String propKey, String fallback) {
        String v = System.getenv(envKey);
        if (v != null && !v.isBlank()) return v;
        v = PROPS.getProperty(propKey);
        return (v == null || v.isBlank()) ? fallback : v;
    }
}
