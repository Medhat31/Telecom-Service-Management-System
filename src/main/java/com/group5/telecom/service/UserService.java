package com.group5.telecom.service;

import com.group5.telecom.dao.UserDAO;
import com.group5.telecom.dao.AuditLogDAO;
import com.group5.telecom.model.User;
import com.group5.telecom.exception.ValidationException;
import com.group5.telecom.util.PasswordUtil;
import java.util.List;

public class UserService {
    private final UserDAO userDAO = new UserDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public User getUserById(int id) {
        return userDAO.findById(id);
    }

    public boolean createUser(User user, int actorUserId) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new ValidationException("Username is required");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new ValidationException("Email is required");
        }
        if (user.getPasswordHash() == null || user.getPasswordHash().trim().isEmpty()) {
            throw new ValidationException("Password is required");
        }

        if (userDAO.findByUsername(user.getUsername()) != null) {
            throw new ValidationException("Username already exists");
        }

        // Encrypt plain password
        user.setPasswordHash(PasswordUtil.hashPassword(user.getPasswordHash()));

        boolean success = userDAO.createUser(user);
        if (success) {
            auditLogDAO.createLog(actorUserId, "Created user: " + user.getUsername());
        }
        return success;
    }

    public boolean updateUser(User user, int actorUserId) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new ValidationException("Username is required");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new ValidationException("Email is required");
        }

        User existing = userDAO.findById(user.getUserId());
        if (existing == null) {
            throw new ValidationException("User not found");
        }

        // If username changes, check uniqueness
        if (!existing.getUsername().equalsIgnoreCase(user.getUsername())) {
            if (userDAO.findByUsername(user.getUsername()) != null) {
                throw new ValidationException("Username already exists");
            }
        }

        boolean success = userDAO.updateUser(user);
        if (success) {
            auditLogDAO.createLog(actorUserId, "Updated user: " + user.getUsername());
        }
        return success;
    }

    public boolean deleteUser(int userId, int actorUserId) {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new ValidationException("User not found");
        }
        if (userId == actorUserId) {
            throw new ValidationException("Cannot delete your own logged-in account");
        }
        boolean success = userDAO.deleteUser(userId);
        if (success) {
            auditLogDAO.createLog(actorUserId, "Deleted user: " + user.getUsername());
        }
        return success;
    }
}
