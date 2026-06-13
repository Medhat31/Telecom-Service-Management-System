package com.group5.telecom.controller;

import com.group5.telecom.service.AuthService;
import com.group5.telecom.model.ApiResponse;
import com.group5.telecom.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/login".equals(pathInfo)) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, String> credentials = JsonUtil.fromJson(req, Map.class);
                String username = credentials.get("username");
                String password = credentials.get("password");

                String token = authService.login(username, password);
                Map<String, String> data = new HashMap<>();
                data.put("token", token);

                JsonUtil.toJson(resp, new ApiResponse<>(true, "Login successful", data));
            } catch (Exception e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
            }
        } else if ("/register".equals(pathInfo)) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, String> body = JsonUtil.fromJson(req, Map.class);
                String username = body.get("username");
                String password = body.get("password");
                String email = body.get("email");

                boolean success = authService.register(username, password, email);
                if (success) {
                    resp.setStatus(HttpServletResponse.SC_CREATED);
                    JsonUtil.toJson(resp, new ApiResponse<>(true, "Operator account registered successfully."));
                } else {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    JsonUtil.toJson(resp, new ApiResponse<>(false, "Registration failed."));
                }
            } catch (Exception e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
            }
        } else if ("/logout".equals(pathInfo)) {
            // JWT is stateless; client just discards it.
            JsonUtil.toJson(resp, new ApiResponse<>(true, "Logged out successfully"));
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Endpoint not found"));
        }
    }
}
