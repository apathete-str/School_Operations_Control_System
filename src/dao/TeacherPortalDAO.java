package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherPortalDAO {

    // Wires up all unique institutional classes assigned to a specific teacher
    public List<Object[]> getTeacherAssignedClasses(int teacherUserId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT DISTINCT c.class_id, c.grade_level, c.section_name " +
                     "FROM class_subjects cs " +
                     "JOIN classes c ON cs.class_id = c.class_id " +
                     "WHERE cs.teacher_id = ? " +
                     "ORDER BY c.grade_level, c.section_name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teacherUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getInt("class_id"),
                        rs.getInt("grade_level") + "-" + rs.getString("section_name")
                    });
                }
            }
        }
        return list;
    }

    // Pulls the student records for a targeted class (Read-only view of names, emails, and birthdays)
    public List<Object[]> getStudentsByClass(int classId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT name, email, date_of_birth FROM students WHERE class_id = ? ORDER BY name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, classId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("date_of_birth")
                    });
                }
            }
        }
        return list;
    }
}