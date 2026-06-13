package com.group5.telecom.controller;

import com.group5.telecom.model.User;
import com.group5.telecom.model.ApiResponse;
import com.group5.telecom.service.UserService;
import com.group5.telecom.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/users/*")
public class UserServlet extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAdmin(req, resp)) return;

        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || "/".equals(pathInfo)) {
                List<User> users = userService.getAllUsers();
                JsonUtil.toJson(resp, new ApiResponse<>(true, "Users retrieved", users));
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                User user = userService.getUserById(id);
                if (user != null) {
                    JsonUtil.toJson(resp, new ApiResponse<>(true, "User retrieved", user));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    JsonUtil.toJson(resp, new ApiResponse<>(false, "User not found"));
                }
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid user ID format"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonUtil.toJson(resp, new ApiResponse<>(false, e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAdmin(req, resp)) return;

        try {
            User user = JsonUtil.fromJson(req, User.class);
            int actorId = (int) req.getAttribute("userId");
            boolean success = userService.createUser(user, actorId);
            if (success) {
                resp.setStatus(HttpServletResponse.SC_CREATED);
                JsonUtil.toJson(resp, new ApiResponse<>(true, "User created successfully", user));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to create user"));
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
            User user = JsonUtil.fromJson(req, User.class);
            int actorId = (int) req.getAttribute("userId");
            boolean success = userService.updateUser(user, actorId);
            if (success) {
                JsonUtil.toJson(resp, new ApiResponse<>(true, "User updated successfully", user));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to update user"));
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
            JsonUtil.toJson(resp, new ApiResponse<>(false, "User ID is required"));
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            int actorId = (int) req.getAttribute("userId");
            boolean success = userService.deleteUser(id, actorId);
            if (success) {
                JsonUtil.toJson(resp, new ApiResponse<>(true, "User deleted successfully"));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonUtil.toJson(resp, new ApiResponse<>(false, "Failed to delete user"));
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonUtil.toJson(resp, new ApiResponse<>(false, "Invalid user ID format"));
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
