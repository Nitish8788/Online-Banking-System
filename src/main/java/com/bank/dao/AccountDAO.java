package com.bank.dao;

import com.bank.model.*;
import com.bank.util.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Data access for accounts and money movement. All money operations are atomic. */
public class AccountDAO {

    public Account findByUser(int userId) throws SQLException {
        String sql = "SELECT id, account_no, balance, status FROM accounts WHERE user_id=?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            return rs.next()
                    ? new Account(rs.getInt(1), rs.getString(2), rs.getBigDecimal(3), "FROZEN".equals(rs.getString(4)))
                    : null;
        }
    }

    public void deposit(int accountId, BigDecimal amt) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                credit(c, accountId, amt);
                log(c, accountId, "DEPOSIT", amt, "Cash deposit");
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }

    public void withdraw(int accountId, BigDecimal amt) throws SQLException, BankException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                if (!debit(c, accountId, amt)) throw new BankException("Insufficient balance.");
                log(c, accountId, "WITHDRAW", amt, "Cash withdrawal");
                c.commit();
            } catch (SQLException | BankException e) { c.rollback(); throw e; }
        }
    }

    public void transfer(int fromId, String toAccountNo, BigDecimal amt) throws SQLException, BankException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                int toId = -1;
                String fromNo;
                try (PreparedStatement ps = c.prepareStatement("SELECT id FROM accounts WHERE account_no=?")) {
                    ps.setString(1, toAccountNo);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) toId = rs.getInt(1);
                }
                try (PreparedStatement ps = c.prepareStatement("SELECT account_no FROM accounts WHERE id=?")) {
                    ps.setInt(1, fromId);
                    ResultSet rs = ps.executeQuery(); rs.next(); fromNo = rs.getString(1);
                }
                if (toId == -1) throw new BankException("Receiver account not found.");
                if (toId == fromId) throw new BankException("Cannot transfer to your own account.");
                if (!debit(c, fromId, amt)) throw new BankException("Insufficient balance.");
                credit(c, toId, amt);
                log(c, fromId, "TRANSFER_OUT", amt, "To " + toAccountNo);
                log(c, toId, "TRANSFER_IN", amt, "From " + fromNo);
                c.commit();
            } catch (SQLException | BankException e) { c.rollback(); throw e; }
        }
    }

    /** Last 20 transactions (used on the dashboard). */
    public List<Txn> history(int accountId) throws SQLException {
        return history(accountId, 20);
    }

    /** Latest transactions, newest first, up to the given limit (used by the CSV statement too). */
    public List<Txn> history(int accountId, int limit) throws SQLException {
        List<Txn> list = new ArrayList<>();
        String sql = "SELECT type, amount, description, created_at FROM transactions WHERE account_id=? ORDER BY id DESC LIMIT ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new Txn(rs.getString(1), rs.getBigDecimal(2), rs.getString(3), rs.getString(4)));
        }
        return list;
    }

    /** Total money in and total money out, as {in, out}. */
    public BigDecimal[] summary(int accountId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(CASE WHEN type IN ('DEPOSIT','TRANSFER_IN') THEN amount END),0), "
                   + "COALESCE(SUM(CASE WHEN type IN ('WITHDRAW','TRANSFER_OUT') THEN amount END),0) "
                   + "FROM transactions WHERE account_id=?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return new BigDecimal[] {rs.getBigDecimal(1), rs.getBigDecimal(2)};
        }
    }

    /** One page of transactions, filtered by type and/or date range (blank filter = ignore). */
    public List<Txn> search(int accountId, String type, String from, String to, int limit, int offset) throws SQLException {
        List<Txn> list = new ArrayList<>();
        String sql = "SELECT type, amount, description, created_at FROM transactions"
                   + where(type, from, to) + " ORDER BY id DESC LIMIT ? OFFSET ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i = bind(ps, accountId, type, from, to);
            ps.setInt(i++, limit);
            ps.setInt(i, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new Txn(rs.getString(1), rs.getBigDecimal(2), rs.getString(3), rs.getString(4)));
        }
        return list;
    }

    /** Number of transactions matching the same filters (used for pagination). */
    public int count(int accountId, String type, String from, String to) throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions" + where(type, from, to);
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, accountId, type, from, to);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    private static boolean has(String v) { return v != null && !v.isEmpty(); }

    private static String where(String type, String from, String to) {
        StringBuilder sb = new StringBuilder(" WHERE account_id=?");
        if (has(type)) sb.append(" AND type=?");
        if (has(from)) sb.append(" AND DATE(created_at) >= ?");
        if (has(to))   sb.append(" AND DATE(created_at) <= ?");
        return sb.toString();
    }

    private static int bind(PreparedStatement ps, int accountId, String type, String from, String to) throws SQLException {
        int i = 1;
        ps.setInt(i++, accountId);
        if (has(type)) ps.setString(i++, type);
        if (has(from)) ps.setString(i++, from);
        if (has(to))   ps.setString(i++, to);
        return i;
    }

    /** Last 6 months of money in / out, oldest first (only months that have transactions). */
    public List<MonthStat> monthly(int accountId) throws SQLException {
        List<MonthStat> list = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(created_at,'%Y-%m') AS ym, "
                   + "SUM(CASE WHEN type IN ('DEPOSIT','TRANSFER_IN') THEN amount ELSE 0 END), "
                   + "SUM(CASE WHEN type IN ('WITHDRAW','TRANSFER_OUT') THEN amount ELSE 0 END) "
                   + "FROM transactions WHERE account_id=? "
                   + "AND created_at >= DATE_SUB(DATE_FORMAT(CURDATE(),'%Y-%m-01'), INTERVAL 5 MONTH) "
                   + "GROUP BY ym ORDER BY ym";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new MonthStat(rs.getString(1), rs.getBigDecimal(2), rs.getBigDecimal(3)));
        }
        return list;
    }

    /** Name of the holder of an account number, or null if there is no such account. */
    public String holderName(String accountNo) throws SQLException {
        String sql = "SELECT u.full_name FROM accounts a JOIN users u ON u.id=a.user_id WHERE a.account_no=?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, accountNo);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString(1) : null;
        }
    }

    // ---- helpers ----
    private void credit(Connection c, int id, BigDecimal amt) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance=balance+? WHERE id=?")) {
            ps.setBigDecimal(1, amt); ps.setInt(2, id); ps.executeUpdate();
        }
    }

    /** Subtracts only if balance is sufficient; returns false otherwise. */
    private boolean debit(Connection c, int id, BigDecimal amt) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance=balance-? WHERE id=? AND balance>=?")) {
            ps.setBigDecimal(1, amt); ps.setInt(2, id); ps.setBigDecimal(3, amt);
            return ps.executeUpdate() == 1;
        }
    }

    private void log(Connection c, int id, String type, BigDecimal amt, String desc) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO transactions(account_id,type,amount,description) VALUES(?,?,?,?)")) {
            ps.setInt(1, id); ps.setString(2, type); ps.setBigDecimal(3, amt); ps.setString(4, desc);
            ps.executeUpdate();
        }
    }
}
