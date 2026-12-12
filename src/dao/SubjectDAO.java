package dao;

import db.DBConnection;
import model.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SubjectDAO {

    // 1. The Save Button (Inserts a new subject into MySQL)
    public boolean addSubject(Subject subject) throws SQLException {
        // We leave out subject_id because DBeaver handles it automatically via Auto-Increment
        String sql = "INSERT INTO subjects (subject_name) VALUES (?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, subject.getSubjectName());
            
            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0; // Returns true if it saved perfectly
        }
    }

    // 2. The Search Finder (Looks up a subject using its ID number)
    public Subject getSubjectById(int subjectId) throws SQLException {
        String sql = "SELECT * FROM subjects WHERE subject_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, subjectId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Pull the text name from the database row
                    String subjectName = rs.getString("subject_name");
                    
                    // Rebuild the Subject object using that information
                    return new Subject(subjectId, subjectName);
                }
            }
        }
        return null; // Returns nothing if no subject matches that ID
    }
}