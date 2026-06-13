package com.group5.telecom.controller;

import com.group5.telecom.model.ServiceOrder;
import com.group5.telecom.model.ApiResponse;
import com.group5.telecom.service.ServiceOrderService;
import com.group5.telecom.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/orders/*")
public class ServiceOrderServlet extends HttpServlet {
    private final ServiceOrderService orderService = new ServiceOrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || "/".equals(pathInfo)) {
                List<ServiceOrder> orders = orderService.getAllOrders();
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Orders retrieved", orders));
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                ServiceOrder order = orderService.getOrderById(id);
                if (order != null) {
                    JsonUtil.toJson(resp, new ApiResponse<>(true, "Order retrieved", order));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    JsonUtil.toJson(resp, new ApiResponse<>(false, "Order not found"));
                }
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid order ID format"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        int actorId = (int) req.getAttribute("userId");
        String role = (String) req.getAttribute("role");

        try {
            if (pathInfo == null || "/".equals(pathInfo)) {
                // Create a new service order
                ServiceOrder order = JsonUtil.fromJson(req, ServiceOrder.class);
                boolean success = orderService.createOrder(order, actorId);
                if (success) {
                    resp.setStatus(HttpServletResponse.SC_CREATED);
                    JsonUtil.toJson(resp, new ApiResponse<>(true, "Order placed successfully", order));
                } else {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to place order"));
                }
            } else {
                // Parse path: /{id}/approve, /{id}/reject, /{id}/cancel
                String[] parts = pathInfo.split("/");
                if (parts.length == 3) {
                    int orderId = Integer.parseInt(parts[1]);
                    String action = parts[2].toLowerCase();

                    if ("approve".equals(action)) {
                        if (!"Admin".equalsIgnoreCase(role)) {
                            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            JsonUtil.toJson(resp, new ApiResponse<>(false, "Access denied. Only administrators can approve orders."));
                            return;
                        }
                        boolean success = orderService.approveOrder(orderId, actorId);
                        if (success) {
                            JsonUtil.toJson(resp, new ApiResponse<>(true, "Order approved and service activated."));
                        } else {
                            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                            JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to approve order."));
                        }
                    } else if ("reject".equals(action)) {
                        if (!"Admin".equalsIgnoreCase(role)) {
                            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            JsonUtil.toJson(resp, new ApiResponse<>(false, "Access denied. Only administrators can reject orders."));
                            return;
                        }
                        boolean success = orderService.rejectOrder(orderId, actorId);
                        if (success) {
                            JsonUtil.toJson(resp, new ApiResponse<>(true, "Order rejected successfully."));
                        } else {
                            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                            JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to reject order."));
                        }
                    } else if ("cancel".equals(action)) {
                        boolean success = orderService.cancelOrder(orderId, actorId);
                        if (success) {
                            JsonUtil.toJson(resp, new ApiResponse<>(true, "Order cancelled successfully."));
                        } else {
                            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                            JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to cancel order."));
                        }
                    } else {
                        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        JsonUtil.toJson(resp, new ApiResponse<>(false, "Unknown order action: " + action));
                    }
                } else {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid action path format"));
                }
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid ID format"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }
}
