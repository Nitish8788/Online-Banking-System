package com.bank.dao;

import com.bank.model.AuditRow;
import com.bank.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Writes and reads the audit log (who did what). Logging never breaks the main action. */
public class AuditDAO {

    public void log(String actor, String action, String details) {
        String sql = "INSERT INTO audit_log(actor,action,details) VALUES(?,?,?)";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, actor);
            ps.setString(2, action);
            ps.setString(3, details == null ? "" : details);
            ps.executeUpdate();
        } catch (SQLException ignored) {
            // audit problems must not stop a customer's transaction
        }
    }

    public List<AuditRow> recent(int limit) throws SQLException {
        List<AuditRow> list = new ArrayList<>();
        String sql = "SELECT actor, action, details, created_at FROM audit_log ORDER BY id DESC LIMIT ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new AuditRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)));
        }
        return list;
    }
}
