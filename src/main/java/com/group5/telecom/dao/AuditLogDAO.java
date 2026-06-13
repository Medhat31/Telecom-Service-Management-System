package com.group5.telecom.dao;

import com.group5.telecom.model.AuditLog;
import com.group5.telecom.util.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDAO {

    public boolean createLog(Integer userId, String action) {
        String sql = "INSERT INTO audit_logs (user_id, action) VALUES (?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (userId != null) {
                ps.setInt(1, userId);
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, action);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Database error in createLog", e);
        }
    }

    public List<AuditLog> getAllLogs() {
        List<AuditLog> logs = new ArrayList<>();
        String sql = "SELECT a.log_id, a.user_id, u.username, a.action, a.created_at " +
                     "FROM audit_logs a " +
                     "LEFT JOIN users u ON a.user_id = u.user_id " +
                     "ORDER BY a.log_id DESC LIMIT 100";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AuditLog log = new AuditLog();
                log.setLogId(rs.getInt("log_id"));
                log.setUserId(rs.getObject("user_id") != null ? rs.getInt("user_id") : null);
                log.setUsername(rs.getString("username") != null ? rs.getString("username") : "System/Guest");
                log.setAction(rs.getString("action"));
                log.setCreatedAt(rs.getTimestamp("created_at"));
                logs.add(log);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in getAllLogs", e);
        }
        return logs;
    }
}
