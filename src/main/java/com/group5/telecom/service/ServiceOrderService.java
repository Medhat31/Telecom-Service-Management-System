package com.group5.telecom.service;

import com.group5.telecom.dao.ServiceOrderDAO;
import com.group5.telecom.dao.ServiceActivationDAO;
import com.group5.telecom.dao.AuditLogDAO;
import com.group5.telecom.model.ServiceOrder;
import com.group5.telecom.model.ServiceActivation;
import com.group5.telecom.exception.ValidationException;
import java.util.List;

public class ServiceOrderService {
    private final ServiceOrderDAO orderDAO = new ServiceOrderDAO();
    private final ServiceActivationDAO activationDAO = new ServiceActivationDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<ServiceOrder> getAllOrders() {
        return orderDAO.getAllOrders();
    }

    public ServiceOrder getOrderById(int orderId) {
        return orderDAO.findById(orderId);
    }

    public boolean createOrder(ServiceOrder order, int actorUserId) {
        if (order.getCustomerId() <= 0) {
            throw new ValidationException("Valid customer selection is required");
        }
        if (order.getServiceId() <= 0) {
            throw new ValidationException("Valid service selection is required");
        }

        order.setOrderStatus("PENDING");
        boolean success = orderDAO.createOrder(order);
        if (success) {
            auditLogDAO.createLog(actorUserId, "Created service order (ID: " + order.getOrderId() + ") for Customer: " + order.getCustomerId());
        }
        return success;
    }

    public boolean approveOrder(int orderId, int actorUserId) {
        ServiceOrder order = orderDAO.findById(orderId);
        if (order == null) {
            throw new ValidationException("Order not found");
        }
        if (!"PENDING".equals(order.getOrderStatus())) {
            throw new ValidationException("Only PENDING orders can be approved");
        }

        // Update Order Status
        boolean success = orderDAO.updateStatus(orderId, "APPROVED");
        if (success) {
            // Auto-create Service Activation with ACTIVE status (TMF640)
            ServiceActivation activation = new ServiceActivation();
            activation.setOrderId(orderId);
            activation.setActivationStatus("ACTIVE");
            activationDAO.createActivation(activation);

            auditLogDAO.createLog(actorUserId, "Approved order (ID: " + orderId + ") and activated service: " + order.getServiceName());
        }
        return success;
    }

    public boolean rejectOrder(int orderId, int actorUserId) {
        ServiceOrder order = orderDAO.findById(orderId);
        if (order == null) {
            throw new ValidationException("Order not found");
        }
        if (!"PENDING".equals(order.getOrderStatus())) {
            throw new ValidationException("Only PENDING orders can be rejected");
        }

        boolean success = orderDAO.updateStatus(orderId, "REJECTED");
        if (success) {
            auditLogDAO.createLog(actorUserId, "Rejected order (ID: " + orderId + ")");
        }
        return success;
    }

    public boolean cancelOrder(int orderId, int actorUserId) {
        ServiceOrder order = orderDAO.findById(orderId);
        if (order == null) {
            throw new ValidationException("Order not found");
        }
        if (!"PENDING".equals(order.getOrderStatus())) {
            throw new ValidationException("Only PENDING orders can be cancelled");
        }

        boolean success = orderDAO.updateStatus(orderId, "CANCELLED");
        if (success) {
            auditLogDAO.createLog(actorUserId, "Cancelled order (ID: " + orderId + ")");
        }
        return success;
    }
}
