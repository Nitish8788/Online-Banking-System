package com.bank.dao;

import com.bank.model.BankException;
import com.bank.model.User;
import com.bank.util.DBConnection;
import java.sql.*;

/** Data access for users (register + login). */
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

    /** Returns the user if credentials match, otherwise null. */
    public User login(String email, String passwordHash) throws SQLException {
        String sql = "SELECT id, full_name, email FROM users WHERE email=? AND password_hash=?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email); ps.setString(2, passwordHash);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? new User(rs.getInt(1), rs.getString(2), rs.getString(3)) : null;
        }
    }
}
