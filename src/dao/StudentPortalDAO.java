package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentPortalDAO {

    // Fetches ONLY the names of students sharing the exact same class_id
    public List<String> getBatchmates(int studentUserId) throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT name FROM students WHERE class_id = " +
                     "(SELECT class_id FROM students WHERE student_id = ?) " +
                     "ORDER BY name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("name"));
                }
            }
        }
        return list;
    }

    // Fetches the subjects assigned to the student's class and their teachers
    public List<Object[]> getClassSubjectsAndTeachers(int studentUserId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.subject_name, t.name AS teacher_name " +
                     "FROM class_subjects cs " +
                     "JOIN subjects s ON cs.subject_id = s.subject_id " +
                     "JOIN teachers t ON cs.teacher_id = t.teacher_id " +
                     "WHERE cs.class_id = (SELECT class_id FROM students WHERE student_id = ?) " +
                     "ORDER BY s.subject_name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("subject_name"),
                        rs.getString("teacher_name")
                    });
                }
            }
        }
        return list;
    }
}