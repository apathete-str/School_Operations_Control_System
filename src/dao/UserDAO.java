package dao;

import db.DBConnection;
import model.User;
import model.UserRole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // 1. The Login Checker Function
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Fill in the two question marks with the actual inputs
            stmt.setString(1, username);
            stmt.setString(2, password); // In a basic app, we match the plain text or raw string directly
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // If we find a match, pull the data out row by row
                    int id = rs.getInt("user_id");
                    String userRoleString = rs.getString("role");
                    
                    // Convert the text from the database back into our Java UserRole enum checklist
                    UserRole role = UserRole.valueOf(userRoleString);
                    
                    // Build and return the complete User object
                    return new User(id, username, password, role);
                }
            }
        }
        // If no match was found, return nothing
        return null;
    }

    // 2. The Account Creation Function
    public boolean register(String username, String password, UserRole role) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role.name()); // Converts the Enum option (like ADMIN) into plain text for MySQL
            
            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0; // Returns true if the account was successfully saved
        }
    }
}