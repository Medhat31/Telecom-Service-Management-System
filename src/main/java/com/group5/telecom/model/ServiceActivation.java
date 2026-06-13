package com.group5.telecom.model;

import java.sql.Timestamp;

public class ServiceActivation {
    private int activationId;
    private int orderId;
    private String activationStatus; // INACTIVE, ACTIVE, SUSPENDED, TERMINATED
    private Timestamp activationDate;

    // Joined fields for convenience
    private String customerName;
    private String serviceName;
    private String orderStatus;

    public ServiceActivation() {}

    public int getActivationId() { return activationId; }
    public void setActivationId(int activationId) { this.activationId = activationId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public String getActivationStatus() { return activationStatus; }
    public void setActivationStatus(String activationStatus) { this.activationStatus = activationStatus; }

    public Timestamp getActivationDate() { return activationDate; }
    public void setActivationDate(Timestamp activationDate) { this.activationDate = activationDate; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
}
