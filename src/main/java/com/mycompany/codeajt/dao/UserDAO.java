package com.mycompany.codeajt.dao;

import com.mycompany.codeajt.model.User;
import com.mycompany.codeajt.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO pattern — all DB operations for the User entity live here.
 */
public class UserDAO {

    /**
     * Inserts a new user. Returns true on success.
     */
    public boolean registerUser(User user) throws SQLException {
        String sql = "INSERT INTO usersAJT (name, email, password) VALUES (?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Validates credentials. Returns the User object on match, null otherwise.
     */
    public User validateUser(String email, String password) throws SQLException {
        String sql = "SELECT id, name, email FROM usersAJT WHERE email = ? AND password = ?";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setName(rs.getString("name"));
                    user.setEmail(rs.getString("email"));
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Checks whether an email is already registered.
     */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT id FROM usersAJT WHERE email = ?";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
