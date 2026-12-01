package com.bank.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.*;

/**
 * Runs once when the app starts. Upgrades an older database automatically
 * (adds role/status columns, creates the fixed_deposits table) and creates a
 * default admin user if none exists. Safe to run on every start.
 */
@WebListener
public class DbInitListener implements ServletContextListener {

    @Override public void contextInitialized(ServletContextEvent event) {
        try (Connection c = DBConnection.get(); Statement st = c.createStatement()) {
            if (!columnExists(c, "users", "role"))
                st.executeUpdate("ALTER TABLE users ADD COLUMN role VARCHAR(10) NOT NULL DEFAULT 'USER'");
            if (!columnExists(c, "accounts", "status"))
                st.executeUpdate("ALTER TABLE accounts ADD COLUMN status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE'");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS fixed_deposits ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, account_id INT NOT NULL, "
                    + "amount DECIMAL(15,2) NOT NULL, rate DECIMAL(5,2) NOT NULL, months INT NOT NULL, "
                    + "maturity_amount DECIMAL(15,2) NOT NULL, started_on DATE NOT NULL, matures_on DATE NOT NULL, "
                    + "status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE', "
                    + "FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS audit_log ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, actor VARCHAR(120), action VARCHAR(40), "
                    + "details VARCHAR(255), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS loans ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, account_id INT NOT NULL, amount DECIMAL(15,2) NOT NULL, "
                    + "rate DECIMAL(5,2) NOT NULL, months INT NOT NULL, emi DECIMAL(15,2) NOT NULL, "
                    + "status VARCHAR(10) NOT NULL DEFAULT 'PENDING', applied_on DATE NOT NULL, decided_on DATE NULL, "
                    + "FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS beneficiaries ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, account_id INT NOT NULL, nickname VARCHAR(60) NOT NULL, "
                    + "beneficiary_account_no VARCHAR(12) NOT NULL, UNIQUE KEY uq_ben (account_id, beneficiary_account_no), "
                    + "FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE)");
            createAdminIfMissing(c);
        } catch (SQLException e) {
            event.getServletContext().log("Database setup failed: " + e.getMessage(), e);
        }
    }

    private boolean columnExists(Connection c, String table, String column) throws SQLException {
        try (ResultSet rs = c.getMetaData().getColumns(c.getCatalog(), null, table, column)) {
            return rs.next();
        }
    }

    private void createAdminIfMissing(Connection c) throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users WHERE role='ADMIN'")) {
            rs.next();
            if (rs.getInt(1) > 0) return;
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO users(full_name,email,password_hash,role) VALUES(?,?,?,'ADMIN')")) {
            ps.setString(1, "Bank Admin");
            ps.setString(2, "admin@gramin.bank");
            ps.setString(3, PasswordUtil.hash("admin123"));
            ps.executeUpdate();
        }
    }
}
