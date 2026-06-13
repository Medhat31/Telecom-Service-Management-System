package com.group5.telecom.dao;

import com.group5.telecom.model.ServiceOrder;
import com.group5.telecom.util.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceOrderDAO {

    public ServiceOrder findById(int orderId) {
        String sql = "SELECT o.order_id, o.customer_id, o.service_id, o.order_status, o.order_date, " +
                     "       concat(c.first_name, ' ', c.last_name) as customer_name, s.service_name, s.monthly_price " +
                     "FROM service_orders o " +
                     "JOIN customers c ON o.customer_id = c.customer_id " +
                     "JOIN service_catalog s ON o.service_id = s.service_id " +
                     "WHERE o.order_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in order findById", e);
        }
        return null;
    }

    public List<ServiceOrder> getAllOrders() {
        List<ServiceOrder> orders = new ArrayList<>();
        String sql = "SELECT o.order_id, o.customer_id, o.service_id, o.order_status, o.order_date, " +
                     "       concat(c.first_name, ' ', c.last_name) as customer_name, s.service_name, s.monthly_price " +
                     "FROM service_orders o " +
                     "JOIN customers c ON o.customer_id = c.customer_id " +
                     "JOIN service_catalog s ON o.service_id = s.service_id " +
                     "ORDER BY o.order_id DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in getAllOrders", e);
        }
        return orders;
    }

    public boolean createOrder(ServiceOrder order) {
        String sql = "INSERT INTO service_orders (customer_id, service_id, order_status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getCustomerId());
            ps.setInt(2, order.getServiceId());
            ps.setString(3, order.getOrderStatus() != null ? order.getOrderStatus() : "PENDING");
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        order.setOrderId(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in createOrder", e);
        }
        return false;
    }

    public boolean updateStatus(int orderId, String status) {
        String sql = "UPDATE service_orders SET order_status = ? WHERE order_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Database error in updateOrderStatus", e);
        }
    }

    public boolean deleteOrder(int orderId) {
        String sql = "DELETE FROM service_orders WHERE order_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Database error in deleteOrder", e);
        }
    }

    private ServiceOrder mapOrder(ResultSet rs) throws SQLException {
        ServiceOrder o = new ServiceOrder();
        o.setOrderId(rs.getInt("order_id"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setServiceId(rs.getInt("service_id"));
        o.setOrderStatus(rs.getString("order_status"));
        o.setOrderDate(rs.getTimestamp("order_date"));
        o.setCustomerName(rs.getString("customer_name"));
        o.setServiceName(rs.getString("service_name"));
        o.setMonthlyPrice(rs.getDouble("monthly_price"));
        return o;
    }
}
