package com.group5.telecom.dao;

import com.group5.telecom.model.ServiceCatalog;
import com.group5.telecom.util.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceCatalogDAO {

    public ServiceCatalog findById(int serviceId) {
        String sql = "SELECT service_id, service_name, description, monthly_price, status FROM service_catalog WHERE service_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapService(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in service findById", e);
        }
        return null;
    }

    public List<ServiceCatalog> getAllServices() {
        List<ServiceCatalog> services = new ArrayList<>();
        String sql = "SELECT service_id, service_name, description, monthly_price, status FROM service_catalog ORDER BY service_id DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                services.add(mapService(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in getAllServices", e);
        }
        return services;
    }

    public boolean createService(ServiceCatalog service) {
        String sql = "INSERT INTO service_catalog (service_name, description, monthly_price, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, service.getServiceName());
            ps.setString(2, service.getDescription());
            ps.setDouble(3, service.getMonthlyPrice());
            ps.setString(4, service.getStatus());
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        service.setServiceId(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error in createService", e);
        }
        return false;
    }

    public boolean updateService(ServiceCatalog service) {
        String sql = "UPDATE service_catalog SET service_name = ?, description = ?, monthly_price = ?, status = ? WHERE service_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, service.getServiceName());
            ps.setString(2, service.getDescription());
            ps.setDouble(3, service.getMonthlyPrice());
            ps.setString(4, service.getStatus());
            ps.setInt(5, service.getServiceId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Database error in updateService", e);
        }
    }

    public boolean deleteService(int serviceId) {
        String sql = "DELETE FROM service_catalog WHERE service_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Database error in deleteService", e);
        }
    }

    private ServiceCatalog mapService(ResultSet rs) throws SQLException {
        ServiceCatalog s = new ServiceCatalog();
        s.setServiceId(rs.getInt("service_id"));
        s.setServiceName(rs.getString("service_name"));
        s.setDescription(rs.getString("description"));
        s.setMonthlyPrice(rs.getDouble("monthly_price"));
        s.setStatus(rs.getString("status"));
        return s;
    }
}
