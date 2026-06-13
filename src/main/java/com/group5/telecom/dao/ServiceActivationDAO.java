package com.group5.telecom.dao;

import com.group5.telecom.model.ServiceActivation;
import com.group5.telecom.util.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceActivationDAO {

    public ServiceActivation findById(int activationId) {
        String sql = "SELECT a.activation_id, a.order_id, a.activation_status, a.activation_date, " +
                     "       concat(c.first_name, ' ', c.last_name) as customer_name, s.service_name, o.order_status " +
                     "FROM service_activations a " +
                     "JOIN service_orders o ON a.order_id = o.order_id " +
                     "JOIN customers c ON o.customer_id = c.customer_id " +
                     "JOIN service_catalog s ON o.service_id = s.service_id " +
                     "WHERE a.activation_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, activationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapActivation(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in activation findById", e);
        }
        return null;
    }

    public ServiceActivation findByOrderId(int orderId) {
        String sql = "SELECT a.activation_id, a.order_id, a.activation_status, a.activation_date, " +
                     "       concat(c.first_name, ' ', c.last_name) as customer_name, s.service_name, o.order_status " +
                     "FROM service_activations a " +
                     "JOIN service_orders o ON a.order_id = o.order_id " +
                     "JOIN customers c ON o.customer_id = c.customer_id " +
                     "JOIN service_catalog s ON o.service_id = s.service_id " +
                     "WHERE a.order_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapActivation(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in activation findByOrderId", e);
        }
        return null;
    }

    public List<ServiceActivation> getAllActivations() {
        List<ServiceActivation> activations = new ArrayList<>();
        String sql = "SELECT a.activation_id, a.order_id, a.activation_status, a.activation_date, " +
                     "       concat(c.first_name, ' ', c.last_name) as customer_name, s.service_name, o.order_status " +
                     "FROM service_activations a " +
                     "JOIN service_orders o ON a.order_id = o.order_id " +
                     "JOIN customers c ON o.customer_id = c.customer_id " +
                     "JOIN service_catalog s ON o.service_id = s.service_id " +
                     "ORDER BY a.activation_id DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                activations.add(mapActivation(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in getAllActivations", e);
        }
        return activations;
    }

    public boolean createActivation(ServiceActivation activation) {
        String sql = "INSERT INTO service_activations (order_id, activation_status) VALUES (?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, activation.getOrderId());
            ps.setString(2, activation.getActivationStatus() != null ? activation.getActivationStatus() : "INACTIVE");
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        activation.setActivationId(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in createActivation", e);
        }
        return false;
    }

    public boolean updateStatus(int activationId, String status) {
        String sql = "UPDATE service_activations SET activation_status = ?, activation_date = CURRENT_TIMESTAMP WHERE activation_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, activationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Database error in updateActivationStatus", e);
        }
    }

    private ServiceActivation mapActivation(ResultSet rs) throws SQLException {
        ServiceActivation a = new ServiceActivation();
        a.setActivationId(rs.getInt("activation_id"));
        a.setOrderId(rs.getInt("order_id"));
        a.setActivationStatus(rs.getString("activation_status"));
        a.setActivationDate(rs.getTimestamp("activation_date"));
        a.setCustomerName(rs.getString("customer_name"));
        a.setServiceName(rs.getString("service_name"));
        a.setOrderStatus(rs.getString("order_status"));
        return a;
    }
}
