package com.group5.telecom.service;

import com.group5.telecom.dao.UserDAO;
import com.group5.telecom.dao.AuditLogDAO;
import com.group5.telecom.model.User;
import com.group5.telecom.util.JwtUtil;
import com.group5.telecom.util.PasswordUtil;
import com.group5.telecom.exception.AuthenticationException;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public String login(String username, String password) {
        User user = userDAO.findByUsername(username);
        if (user == null || !PasswordUtil.checkPassword(password, user.getPasswordHash())) {
            auditLogDAO.createLog(null, "Failed login attempt for username: " + username);
            throw new AuthenticationException("Invalid username or password");
        }
        
        String token = JwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRoleName());
        auditLogDAO.createLog(user.getUserId(), "User logged in successfully");
        return token;
    }

    public boolean register(String username, String password, String email) {
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Username, email, and password are required.");
        }

        if (userDAO.findByUsername(username) != null) {
            throw new IllegalArgumentException("Username already exists.");
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setEmail(email.trim());
        user.setPasswordHash(PasswordUtil.hashPassword(password));
        user.setRoleId(2); // Default to Operator role (role_id = 2)

        boolean success = userDAO.createUser(user);
        if (success) {
            auditLogDAO.createLog(user.getUserId(), "Self-registered new Operator account.");
        }
        return success;
    }
}
