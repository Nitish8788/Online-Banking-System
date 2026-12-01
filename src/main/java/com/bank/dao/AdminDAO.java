package com.bank.dao;

import com.bank.model.AdminRow;
import com.bank.model.AdminTxn;
import com.bank.util.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Queries used by the admin panel. */
public class AdminDAO {

    public List<AdminRow> users() throws SQLException {
        List<AdminRow> list = new ArrayList<>();
        String sql = "SELECT u.id, u.full_name, u.email, u.role, a.id, a.account_no, a.balance, a.status "
                   + "FROM users u LEFT JOIN accounts a ON a.user_id=u.id ORDER BY u.id";
        try (Connection c = DBConnection.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new AdminRow(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getInt(5), rs.getString(6), rs.getBigDecimal(7), rs.getString(8)));
        }
        return list;
    }

    public List<AdminTxn> recent(int limit) throws SQLException {
        List<AdminTxn> list = new ArrayList<>();
        String sql = "SELECT a.account_no, t.type, t.amount, t.description, t.created_at FROM transactions t "
                   + "JOIN accounts a ON a.id=t.account_id ORDER BY t.id DESC LIMIT ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new AdminTxn(rs.getString(1), rs.getString(2), rs.getBigDecimal(3), rs.getString(4), rs.getString(5)));
        }
        return list;
    }

    public BigDecimal totalBalance() throws SQLException {
        try (Connection c = DBConnection.get(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(balance),0) FROM accounts")) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    public void setFrozen(int accountId, boolean frozen) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("UPDATE accounts SET status=? WHERE id=?")) {
            ps.setString(1, frozen ? "FROZEN" : "ACTIVE");
            ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }
}
