package com.group5.telecom.service;

import com.group5.telecom.dao.ServiceActivationDAO;
import com.group5.telecom.dao.AuditLogDAO;
import com.group5.telecom.model.ServiceActivation;
import com.group5.telecom.exception.ValidationException;
import java.util.List;

public class ServiceActivationService {
    private final ServiceActivationDAO activationDAO = new ServiceActivationDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<ServiceActivation> getAllActivations() {
        return activationDAO.getAllActivations();
    }

    public ServiceActivation getActivationById(int activationId) {
        return activationDAO.findById(activationId);
    }

    public boolean suspendService(int activationId, int actorUserId) {
        ServiceActivation activation = activationDAO.findById(activationId);
        if (activation == null) {
            throw new ValidationException("Activation record not found");
        }
        if (!"ACTIVE".equals(activation.getActivationStatus())) {
            throw new ValidationException("Only ACTIVE services can be suspended");
        }

        boolean success = activationDAO.updateStatus(activationId, "SUSPENDED");
        if (success) {
            auditLogDAO.createLog(actorUserId, "Suspended service activation (ID: " + activationId + ") for " + activation.getServiceName());
        }
        return success;
    }

    public boolean resumeService(int activationId, int actorUserId) {
        ServiceActivation activation = activationDAO.findById(activationId);
        if (activation == null) {
            throw new ValidationException("Activation record not found");
        }
        if (!"SUSPENDED".equals(activation.getActivationStatus())) {
            throw new ValidationException("Only SUSPENDED services can be resumed");
        }

        boolean success = activationDAO.updateStatus(activationId, "ACTIVE");
        if (success) {
            auditLogDAO.createLog(actorUserId, "Resumed service activation (ID: " + activationId + ") for " + activation.getServiceName());
        }
        return success;
    }

    public boolean deactivateService(int activationId, int actorUserId) {
        ServiceActivation activation = activationDAO.findById(activationId);
        if (activation == null) {
            throw new ValidationException("Activation record not found");
        }
        if ("TERMINATED".equals(activation.getActivationStatus())) {
            throw new ValidationException("Service is already deactivated/terminated");
        }

        boolean success = activationDAO.updateStatus(activationId, "TERMINATED");
        if (success) {
            auditLogDAO.createLog(actorUserId, "Deactivated/Terminated service activation (ID: " + activationId + ") for " + activation.getServiceName());
        }
        return success;
    }
}
