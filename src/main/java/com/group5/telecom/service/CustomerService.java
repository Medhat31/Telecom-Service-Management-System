package com.group5.telecom.service;

import com.group5.telecom.dao.CustomerDAO;
import com.group5.telecom.dao.AuditLogDAO;
import com.group5.telecom.model.Customer;
import com.group5.telecom.exception.ValidationException;
import java.util.List;

public class CustomerService {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<Customer> getAllCustomers() {
        return customerDAO.getAllCustomers();
    }

    public Customer getCustomerById(int customerId) {
        return customerDAO.findById(customerId);
    }

    public boolean createCustomer(Customer customer, int actorUserId) {
        validateCustomer(customer);
        if (customerDAO.findByEmail(customer.getEmail()) != null) {
            throw new ValidationException("Customer email already registered");
        }
        boolean success = customerDAO.createCustomer(customer);
        if (success) {
            auditLogDAO.createLog(actorUserId, "Created customer: " + customer.getFirstName() + " " + customer.getLastName());
        }
        return success;
    }

    public boolean updateCustomer(Customer customer, int actorUserId) {
        validateCustomer(customer);
        Customer existing = customerDAO.findById(customer.getCustomerId());
        if (existing == null) {
            throw new ValidationException("Customer not found");
        }
        if (!existing.getEmail().equalsIgnoreCase(customer.getEmail())) {
            if (customerDAO.findByEmail(customer.getEmail()) != null) {
                throw new ValidationException("Customer email already registered to another customer");
            }
        }
        boolean success = customerDAO.updateCustomer(customer);
        if (success) {
            auditLogDAO.createLog(actorUserId, "Updated customer details for customer ID: " + customer.getCustomerId());
        }
        return success;
    }

    public boolean deleteCustomer(int customerId, int actorUserId) {
        Customer existing = customerDAO.findById(customerId);
        if (existing == null) {
            throw new ValidationException("Customer not found");
        }
        boolean success = customerDAO.deleteCustomer(customerId);
        if (success) {
            auditLogDAO.createLog(actorUserId, "Deleted customer: " + existing.getFirstName() + " " + existing.getLastName());
        }
        return success;
    }

    private void validateCustomer(Customer c) {
        if (c.getFirstName() == null || c.getFirstName().trim().isEmpty()) {
            throw new ValidationException("First name is required");
        }
        if (c.getLastName() == null || c.getLastName().trim().isEmpty()) {
            throw new ValidationException("Last name is required");
        }
        if (c.getEmail() == null || c.getEmail().trim().isEmpty()) {
            throw new ValidationException("Email address is required");
        }
    }
}
