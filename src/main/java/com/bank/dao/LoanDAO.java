package com.bank.dao;

import com.bank.model.AdminLoan;
import com.bank.model.BankException;
import com.bank.model.Loan;
import com.bank.util.DBConnection;
import com.bank.util.FinanceUtil;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Loan applications: customers apply, the admin approves (money is credited) or rejects. */
public class LoanDAO {

    public void apply(int accountId, BigDecimal amount, int months) throws SQLException, BankException {
        try (Connection c = DBConnection.get()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM loans WHERE account_id=? AND status='PENDING'")) {
                ps.setInt(1, accountId);
                ResultSet rs = ps.executeQuery();
                rs.next();
                if (rs.getInt(1) >= 3) throw new BankException("You already have 3 pending applications.");
            }
            BigDecimal rate = FinanceUtil.loanRate(months);
            BigDecimal emi = FinanceUtil.emi(amount, rate, months);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO loans(account_id,amount,rate,months,emi,applied_on) VALUES(?,?,?,?,?,?)")) {
                ps.setInt(1, accountId); ps.setBigDecimal(2, amount); ps.setBigDecimal(3, rate);
                ps.setInt(4, months); ps.setBigDecimal(5, emi); ps.setDate(6, Date.valueOf(LocalDate.now()));
                ps.executeUpdate();
            }
        }
    }

    public List<Loan> list(int accountId) throws SQLException {
        List<Loan> list = new ArrayList<>();
        String sql = "SELECT id, amount, rate, months, emi, status, applied_on FROM loans WHERE account_id=? ORDER BY id DESC";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new Loan(rs.getInt(1), rs.getBigDecimal(2), rs.getBigDecimal(3), rs.getInt(4),
                        rs.getBigDecimal(5), rs.getString(6), rs.getString(7)));
        }
        return list;
    }

    public List<AdminLoan> pending() throws SQLException {
        List<AdminLoan> list = new ArrayList<>();
        String sql = "SELECT l.id, u.full_name, a.account_no, l.amount, l.rate, l.months, l.emi, l.applied_on "
                   + "FROM loans l JOIN accounts a ON a.id=l.account_id JOIN users u ON u.id=a.user_id "
                   + "WHERE l.status='PENDING' ORDER BY l.id";
        try (Connection c = DBConnection.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new AdminLoan(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4),
                        rs.getBigDecimal(5), rs.getInt(6), rs.getBigDecimal(7), rs.getString(8)));
        }
        return list;
    }

    /** Approves or rejects a pending loan. Approval credits the amount to the customer's account. */
    public String decide(int loanId, boolean approve) throws SQLException, BankException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                int accountId;
                BigDecimal amount;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT account_id, amount FROM loans WHERE id=? AND status='PENDING' FOR UPDATE")) {
                    ps.setInt(1, loanId);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) throw new BankException("Loan not found or already decided.");
                    accountId = rs.getInt(1);
                    amount = rs.getBigDecimal(2);
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE loans SET status=?, decided_on=? WHERE id=?")) {
                    ps.setString(1, approve ? "APPROVED" : "REJECTED");
                    ps.setDate(2, Date.valueOf(LocalDate.now()));
                    ps.setInt(3, loanId);
                    ps.executeUpdate();
                }
                if (approve) {
                    try (PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance=balance+? WHERE id=?")) {
                        ps.setBigDecimal(1, amount); ps.setInt(2, accountId); ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO transactions(account_id,type,amount,description) VALUES(?,?,?,?)")) {
                        ps.setInt(1, accountId); ps.setString(2, "DEPOSIT"); ps.setBigDecimal(3, amount);
                        ps.setString(4, "Loan #" + loanId + " disbursed");
                        ps.executeUpdate();
                    }
                }
                c.commit();
                return "Loan #" + loanId + " of " + amount + (approve ? " approved" : " rejected");
            } catch (SQLException | BankException e) { c.rollback(); throw e; }
        }
    }
}
