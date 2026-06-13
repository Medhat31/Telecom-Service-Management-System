package com.group5.telecom.controller;

import com.group5.telecom.model.ServiceCatalog;
import com.group5.telecom.model.ApiResponse;
import com.group5.telecom.service.ServiceCatalogService;
import com.group5.telecom.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/services/*")
public class ServiceCatalogServlet extends HttpServlet {
    private final ServiceCatalogService catalogService = new ServiceCatalogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || "/".equals(pathInfo)) {
                List<ServiceCatalog> services = catalogService.getAllServices();
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Catalog services retrieved", services));
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                ServiceCatalog service = catalogService.getServiceById(id);
                if (service != null) {
                    JsonUtil.toJson(resp, new ApiResponse<>(true, "Catalog service retrieved", service));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    JsonUtil.toJson(resp, new ApiResponse<>(false, "Catalog service not found"));
                }
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid service ID format"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAdmin(req, resp)) return;

        try {
            ServiceCatalog service = JsonUtil.fromJson(req, ServiceCatalog.class);
            int actorId = (int) req.getAttribute("userId");
            boolean success = catalogService.createService(service, actorId);
            if (success) {
                resp.setStatus(HttpServletResponse.SC_CREATED);
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Service created successfully in catalog", service));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to create catalog service"));
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAdmin(req, resp)) return;

        try {
            ServiceCatalog service = JsonUtil.fromJson(req, ServiceCatalog.class);
            int actorId = (int) req.getAttribute("userId");
            boolean success = catalogService.updateService(service, actorId);
            if (success) {
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Service updated successfully in catalog", service));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to update catalog service"));
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAdmin(req, resp)) return;

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Service ID is required"));
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            int actorId = (int) req.getAttribute("userId");
            boolean success = catalogService.deleteService(id, actorId);
            if (success) {
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Service deleted successfully from catalog"));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to delete catalog service"));
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid service ID format"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }

    private boolean isAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String role = (String) req.getAttribute("role");
        if (!"Admin".equalsIgnoreCase(role)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Access denied. Administrator privileges required."));
            return false;
        }
        return true;
    }
}
