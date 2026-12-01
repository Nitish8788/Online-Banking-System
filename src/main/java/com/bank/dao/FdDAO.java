package com.bank.dao;

import com.bank.model.BankException;
import com.bank.model.FixedDeposit;
import com.bank.util.DBConnection;
import com.bank.util.FinanceUtil;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Data access for fixed deposits. Money moves between the account and the FD atomically. */
public class FdDAO {

    public List<FixedDeposit> list(int accountId) throws SQLException {
        List<FixedDeposit> list = new ArrayList<>();
        String sql = "SELECT id, amount, rate, months, maturity_amount, matures_on, status "
                   + "FROM fixed_deposits WHERE account_id=? ORDER BY id DESC";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LocalDate matures = rs.getDate(6).toLocalDate();
                list.add(new FixedDeposit(rs.getInt(1), rs.getBigDecimal(2), rs.getBigDecimal(3), rs.getInt(4),
                        rs.getBigDecimal(5), matures.toString(), rs.getString(7), !matures.isAfter(LocalDate.now())));
            }
        }
        return list;
    }

    /** Takes the amount from the account and opens a fixed deposit for the given term. */
    public void create(int accountId, BigDecimal amount, int months) throws SQLException, BankException {
        if (!FinanceUtil.isValidFdTerm(months)) throw new BankException("Choose a valid FD term.");
        BigDecimal rate = FinanceUtil.fdRate(months);
        BigDecimal maturity = FinanceUtil.fdMaturity(amount, rate, months);
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE accounts SET balance=balance-? WHERE id=? AND balance>=?")) {
                    ps.setBigDecimal(1, amount); ps.setInt(2, accountId); ps.setBigDecimal(3, amount);
                    if (ps.executeUpdate() != 1) throw new BankException("Insufficient balance.");
                }
                int fdId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO fixed_deposits(account_id,amount,rate,months,maturity_amount,started_on,matures_on) "
                      + "VALUES(?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    LocalDate today = LocalDate.now();
                    ps.setInt(1, accountId); ps.setBigDecimal(2, amount); ps.setBigDecimal(3, rate);
                    ps.setInt(4, months); ps.setBigDecimal(5, maturity);
                    ps.setDate(6, Date.valueOf(today)); ps.setDate(7, Date.valueOf(today.plusMonths(months)));
                    ps.executeUpdate();
                    ResultSet k = ps.getGeneratedKeys(); k.next();
                    fdId = k.getInt(1);
                }
                log(c, accountId, "TRANSFER_OUT", amount, "Fixed deposit #" + fdId);
                c.commit();
            } catch (SQLException | BankException e) { c.rollback(); throw e; }
        }
    }

    /** Closes an FD. Matured FD pays principal + interest; early closure pays principal only. */
    public void close(int accountId, int fdId) throws SQLException, BankException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                BigDecimal principal, maturity;
                boolean matured;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT amount, maturity_amount, matures_on FROM fixed_deposits "
                      + "WHERE id=? AND account_id=? AND status='ACTIVE' FOR UPDATE")) {
                    ps.setInt(1, fdId); ps.setInt(2, accountId);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) throw new BankException("Fixed deposit not found or already closed.");
                    principal = rs.getBigDecimal(1); maturity = rs.getBigDecimal(2); matured = !rs.getDate(3).toLocalDate().isAfter(LocalDate.now());
                }
                BigDecimal payout = matured ? maturity : principal;
                try (PreparedStatement ps = c.prepareStatement("UPDATE fixed_deposits SET status='CLOSED' WHERE id=?")) {
                    ps.setInt(1, fdId); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance=balance+? WHERE id=?")) {
                    ps.setBigDecimal(1, payout); ps.setInt(2, accountId); ps.executeUpdate();
                }
                log(c, accountId, "TRANSFER_IN", payout,
                        matured ? "FD #" + fdId + " matured" : "FD #" + fdId + " closed early (no interest)");
                c.commit();
            } catch (SQLException | BankException e) { c.rollback(); throw e; }
        }
    }

    private void log(Connection c, int accountId, String type, BigDecimal amt, String desc) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO transactions(account_id,type,amount,description) VALUES(?,?,?,?)")) {
            ps.setInt(1, accountId); ps.setString(2, type); ps.setBigDecimal(3, amt); ps.setString(4, desc);
            ps.executeUpdate();
        }
    }
}
