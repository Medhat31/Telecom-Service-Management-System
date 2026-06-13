package com.group5.telecom.controller;

import com.group5.telecom.model.Customer;
import com.group5.telecom.model.ApiResponse;
import com.group5.telecom.service.CustomerService;
import com.group5.telecom.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/customers/*")
public class CustomerServlet extends HttpServlet {
    private final CustomerService customerService = new CustomerService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || "/".equals(pathInfo)) {
                List<Customer> customers = customerService.getAllCustomers();
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Customers retrieved", customers));
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                Customer customer = customerService.getCustomerById(id);
                if (customer != null) {
                    JsonUtil.toJson(resp, new ApiResponse<>(true, "Customer retrieved", customer));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    JsonUtil.toJson(resp, new ApiResponse<>(false, "Customer not found"));
                }
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid customer ID format"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Customer customer = JsonUtil.fromJson(req, Customer.class);
            int actorId = (int) req.getAttribute("userId");
            boolean success = customerService.createCustomer(customer, actorId);
            if (success) {
                resp.setStatus(HttpServletResponse.SC_CREATED);
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Customer created successfully", customer));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to create customer"));
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Customer customer = JsonUtil.fromJson(req, Customer.class);
            int actorId = (int) req.getAttribute("userId");
            boolean success = customerService.updateCustomer(customer, actorId);
            if (success) {
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Customer updated successfully", customer));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to update customer"));
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Customer ID is required"));
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            int actorId = (int) req.getAttribute("userId");
            boolean success = customerService.deleteCustomer(id, actorId);
            if (success) {
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Customer deleted successfully"));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to delete customer"));
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid customer ID format"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }
}
