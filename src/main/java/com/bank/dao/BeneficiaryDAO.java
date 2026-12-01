package com.bank.dao;

import com.bank.model.BankException;
import com.bank.model.Beneficiary;
import com.bank.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Saved receivers for quick transfers. */
public class BeneficiaryDAO {

    public List<Beneficiary> list(int accountId) throws SQLException {
        List<Beneficiary> list = new ArrayList<>();
        String sql = "SELECT b.id, b.nickname, b.beneficiary_account_no, u.full_name FROM beneficiaries b "
                   + "LEFT JOIN accounts a ON a.account_no=b.beneficiary_account_no "
                   + "LEFT JOIN users u ON u.id=a.user_id WHERE b.account_id=? ORDER BY b.nickname";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new Beneficiary(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
        }
        return list;
    }

    public void add(int accountId, String nickname, String accountNo) throws SQLException, BankException {
        try (Connection c = DBConnection.get()) {
            int targetId = -1;
            try (PreparedStatement ps = c.prepareStatement("SELECT id FROM accounts WHERE account_no=?")) {
                ps.setString(1, accountNo);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) targetId = rs.getInt(1);
            }
            if (targetId == -1) throw new BankException("No account found with this number.");
            if (targetId == accountId) throw new BankException("You cannot add your own account.");
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO beneficiaries(account_id,nickname,beneficiary_account_no) VALUES(?,?,?)")) {
                ps.setInt(1, accountId); ps.setString(2, nickname); ps.setString(3, accountNo);
                ps.executeUpdate();
            } catch (SQLIntegrityConstraintViolationException e) {
                throw new BankException("This account is already in your list.");
            }
        }
    }

    public void delete(int accountId, int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM beneficiaries WHERE id=? AND account_id=?")) {
            ps.setInt(1, id); ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }
}
