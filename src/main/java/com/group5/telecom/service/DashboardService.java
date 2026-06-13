package com.group5.telecom.service;

import com.group5.telecom.util.DatabaseUtil;
import com.group5.telecom.dao.AuditLogDAO;
import com.group5.telecom.model.AuditLog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardService {
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        String customerSql = "SELECT COUNT(*) FROM customers";
        String serviceSql = "SELECT COUNT(*) FROM service_catalog WHERE status = 'ACTIVE'";
        String orderSql = "SELECT order_status, COUNT(*) FROM service_orders GROUP BY order_status";
        String activationSql = "SELECT activation_status, COUNT(*) FROM service_activations GROUP BY activation_status";

        try (Connection conn = DatabaseUtil.getConnection()) {
            
            // Total customers count
            try (PreparedStatement ps = conn.prepareStatement(customerSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("totalCustomers", rs.getInt(1));
                }
            }

            // Active Services count
            try (PreparedStatement ps = conn.prepareStatement(serviceSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("activeServices", rs.getInt(1));
                }
            }

            // Orders stats by status
            Map<String, Integer> ordersByStatus = new HashMap<>();
            ordersByStatus.put("PENDING", 0);
            ordersByStatus.put("APPROVED", 0);
            ordersByStatus.put("REJECTED", 0);
            ordersByStatus.put("CANCELLED", 0);
            try (PreparedStatement ps = conn.prepareStatement(orderSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString(1);
                    if (status != null) {
                        ordersByStatus.put(status, rs.getInt(2));
                    }
                }
            }
            stats.put("orders", ordersByStatus);

            // Activations stats by status
            Map<String, Integer> activationsByStatus = new HashMap<>();
            activationsByStatus.put("INACTIVE", 0);
            activationsByStatus.put("ACTIVE", 0);
            activationsByStatus.put("SUSPENDED", 0);
            activationsByStatus.put("TERMINATED", 0);
            try (PreparedStatement ps = conn.prepareStatement(activationSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString(1);
                    if (status != null) {
                        activationsByStatus.put(status, rs.getInt(2));
                    }
                }
            }
            stats.put("activations", activationsByStatus);

            // Fetch recent audit logs (limit 20)
            List<AuditLog> logs = auditLogDAO.getAllLogs();
            stats.put("recentLogs", logs);

        } catch (SQLException e) {
            throw new RuntimeException("Database error in getStats", e);
        }
        return stats;
    }
}
