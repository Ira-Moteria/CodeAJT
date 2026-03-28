package com.mycompany.codeajt.service;

import com.mycompany.codeajt.dao.UserDAO;
import com.mycompany.codeajt.model.User;

import java.sql.SQLException;

/**
 * Business logic for authentication.
 * Delegates all DB operations to UserDAO.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Registers a new user after validating input and checking for duplicates.
     * @return null on success, or an error message string
     */
    public String register(String name, String email, String password) {
        if (name == null || name.isBlank())     return "Name is required.";
        if (email == null || email.isBlank())   return "Email is required.";
        if (password == null || password.length() < 6) return "Password must be at least 6 characters.";

        try {
            if (userDAO.emailExists(email)) {
                return "An account with this email already exists.";
            }
            User user = new User(name.trim(), email.trim().toLowerCase(), password);
            userDAO.registerUser(user);
            return null; // success
        } catch (SQLException e) {
            System.err.println("[AuthService] Registration error: " + e.getMessage());
            return "Database error. Please try again.";
        }
    }

    /**
     * Validates login credentials.
     * @return User object on success, null on failure
     */
    public User login(String email, String password) {
        if (email == null || password == null) return null;
        try {
            return userDAO.validateUser(email.trim().toLowerCase(), password);
        } catch (SQLException e) {
            System.err.println("[AuthService] Login error: " + e.getMessage());
            return null;
        }
    }
}
