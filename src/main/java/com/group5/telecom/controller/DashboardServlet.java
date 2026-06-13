package com.group5.telecom.controller;

import com.group5.telecom.service.DashboardService;
import com.group5.telecom.model.ApiResponse;
import com.group5.telecom.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/dashboard")
public class DashboardServlet extends HttpServlet {
    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Map<String, Object> stats = dashboardService.getStats();
            JsonUtil.toJson(resp, new ApiResponse<>(true, "Dashboard statistics retrieved successfully", stats));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }
}
