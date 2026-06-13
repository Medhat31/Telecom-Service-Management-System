package com.group5.telecom.service;

import com.group5.telecom.dao.ServiceCatalogDAO;
import com.group5.telecom.dao.AuditLogDAO;
import com.group5.telecom.model.ServiceCatalog;
import com.group5.telecom.exception.ValidationException;
import java.util.List;

public class ServiceCatalogService {
    private final ServiceCatalogDAO serviceDAO = new ServiceCatalogDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<ServiceCatalog> getAllServices() {
        return serviceDAO.getAllServices();
    }

    public ServiceCatalog getServiceById(int serviceId) {
        return serviceDAO.findById(serviceId);
    }

    public boolean createService(ServiceCatalog service, int actorUserId) {
        validateService(service);
        boolean success = serviceDAO.createService(service);
        if (success) {
            auditLogDAO.createLog(actorUserId, "Created service catalog item: " + service.getServiceName());
        }
        return success;
    }

    public boolean updateService(ServiceCatalog service, int actorUserId) {
        validateService(service);
        ServiceCatalog existing = serviceDAO.findById(service.getServiceId());
        if (existing == null) {
            throw new ValidationException("Service not found in catalog");
        }
        boolean success = serviceDAO.updateService(service);
        if (success) {
            auditLogDAO.createLog(actorUserId, "Updated service catalog item: " + service.getServiceName());
        }
        return success;
    }

    public boolean deleteService(int serviceId, int actorUserId) {
        ServiceCatalog existing = serviceDAO.findById(serviceId);
        if (existing == null) {
            throw new ValidationException("Service not found in catalog");
        }
        boolean success = serviceDAO.deleteService(serviceId);
        if (success) {
            auditLogDAO.createLog(actorUserId, "Deleted service catalog item: " + existing.getServiceName());
        }
        return success;
    }

    private void validateService(ServiceCatalog s) {
        if (s.getServiceName() == null || s.getServiceName().trim().isEmpty()) {
            throw new ValidationException("Service name is required");
        }
        if (s.getMonthlyPrice() < 0) {
            throw new ValidationException("Monthly price cannot be negative");
        }
        if (s.getStatus() == null || (!s.getStatus().equals("ACTIVE") && !s.getStatus().equals("INACTIVE"))) {
            s.setStatus("ACTIVE");
        }
    }
}
