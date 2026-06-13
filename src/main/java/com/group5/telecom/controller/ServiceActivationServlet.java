package com.group5.telecom.controller;

import com.group5.telecom.model.ServiceActivation;
import com.group5.telecom.model.ApiResponse;
import com.group5.telecom.service.ServiceActivationService;
import com.group5.telecom.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/activations/*")
public class ServiceActivationServlet extends HttpServlet {
    private final ServiceActivationService activationService = new ServiceActivationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || "/".equals(pathInfo)) {
                List<ServiceActivation> activations = activationService.getAllActivations();
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Activations retrieved", activations));
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                ServiceActivation activation = activationService.getActivationById(id);
                if (activation != null) {
                    JsonUtil.toJson(resp, new ApiResponse<>(true, "Activation retrieved", activation));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    JsonUtil.toJson(resp, new ApiResponse<>(false, "Activation record not found"));
                }
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid activation ID format"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        int actorId = (int) req.getAttribute("userId");

        if (pathInfo == null || "/".equals(pathInfo)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Action path is required"));
            return;
        }

        try {
            String[] parts = pathInfo.split("/");
            if (parts.length == 3) {
                int activationId = Integer.parseInt(parts[1]);
                String action = parts[2].toLowerCase();

                boolean success = false;
                if ("suspend".equals(action)) {
                    success = activationService.suspendService(activationId, actorId);
                    if (success) {
                        JsonUtil.toJson(resp, new ApiResponse<>(true, "Service suspended successfully"));
                    }
                } else if ("resume".equals(action)) {
                    success = activationService.resumeService(activationId, actorId);
                    if (success) {
                        JsonUtil.toJson(resp, new ApiResponse<>(true, "Service resumed successfully"));
                    }
                } else if ("deactivate".equals(action)) {
                    success = activationService.deactivateService(activationId, actorId);
                    if (success) {
                        JsonUtil.toJson(resp, new ApiResponse<>(true, "Service deactivated successfully"));
                    }
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    JsonUtil.toJson(resp, new ApiResponse<>(false, "Unknown activation action: " + action));
                    return;
                }

                if (!success) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to perform action: " + action));
                }
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid activation action URL structure"));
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
