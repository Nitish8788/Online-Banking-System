package com.bank.dao;

import com.bank.model.BankException;
import com.bank.model.User;
import com.bank.util.DBConnection;
import com.bank.util.PasswordUtil;
import java.sql.*;

/** Data access for users (register, login, change password). */
public class UserDAO {

    /** Creates a user and a zero-balance account in one transaction. */
    public void register(String name, String email, String passwordHash) throws SQLException, BankException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try (PreparedStatement u = c.prepareStatement(
                    "INSERT INTO users(full_name,email,password_hash) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                u.setString(1, name); u.setString(2, email); u.setString(3, passwordHash);
                u.executeUpdate();
                ResultSet k = u.getGeneratedKeys(); k.next();
                try (PreparedStatement a = c.prepareStatement("INSERT INTO accounts(user_id,account_no) VALUES(?,?)")) {
                    a.setInt(1, k.getInt(1));
                    a.setString(2, String.valueOf(1_000_000_000L + (long) (Math.random() * 8_999_999_999L)));
                    a.executeUpdate();
                }
                c.commit();
            } catch (SQLIntegrityConstraintViolationException e) {
                c.rollback();
                throw new BankException("Email already registered.");
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * Returns the user if email + password match, otherwise null.
     * Old SHA-256 accounts still work and are upgraded to BCrypt on their next login.
     */
    public User login(String email, String rawPassword) throws SQLException {
        String sql = "SELECT id, full_name, email, password_hash, role FROM users WHERE email=?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;
            int id = rs.getInt(1);
            String name = rs.getString(2), mail = rs.getString(3), stored = rs.getString(4), role = rs.getString(5);
            if (!PasswordUtil.verify(rawPassword, stored)) return null;
            if (!PasswordUtil.isBcrypt(stored)) upgradeHash(c, id, rawPassword);
            return new User(id, name, mail, role == null ? "USER" : role);
        }
    }

    /** Changes the password after checking the current one. */
    public void changePassword(int userId, String current, String newPassword) throws SQLException, BankException {
        try (Connection c = DBConnection.get()) {
            String stored;
            try (PreparedStatement ps = c.prepareStatement("SELECT password_hash FROM users WHERE id=?")) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) throw new BankException("User not found.");
                stored = rs.getString(1);
            }
            if (!PasswordUtil.verify(current, stored)) throw new BankException("Current password is wrong.");
            upgradeHash(c, userId, newPassword);
        }
    }

    private void upgradeHash(Connection c, int userId, String rawPassword) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash=? WHERE id=?")) {
            ps.setString(1, PasswordUtil.hash(rawPassword));
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}
