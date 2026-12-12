package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClassSubjectDAO {

    // Pulls all subjects assigned to a class along with their assigned teachers
    public List<Object[]> getAssignmentsByClass(int classId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT cs.subject_id, s.subject_name, cs.teacher_id, t.name AS teacher_name " +
                     "FROM class_subjects cs " +
                     "JOIN subjects s ON cs.subject_id = s.subject_id " +
                     "JOIN teachers t ON cs.teacher_id = t.teacher_id " +
                     "WHERE cs.class_id = ? ORDER BY s.subject_name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, classId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("subject_name"),
                        rs.getString("teacher_name"),
                        rs.getInt("subject_id"),
                        rs.getInt("teacher_id")
                    });
                }
            }
        }
        return list;
    }

    // Filters and returns only teachers who have this subject listed as their specialization
    public List<Object[]> getTeachersBySpecialization(int subjectId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT teacher_id, name FROM teachers WHERE specialization_subject_id = ? ORDER BY name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getInt("teacher_id"), rs.getString("name")});
                }
            }
        }
        return list;
    }

    public boolean assignSubjectToClass(int classId, int subjectId, int teacherId) throws SQLException {
        String sql = "INSERT INTO class_subjects (class_id, subject_id, teacher_id) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, classId);
            stmt.setInt(2, subjectId);
            stmt.setInt(3, teacherId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateAssignmentTeacher(int classId, int subjectId, int newTeacherId) throws SQLException {
        String sql = "UPDATE class_subjects SET teacher_id = ? WHERE class_id = ? AND subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newTeacherId);
            stmt.setInt(2, classId);
            stmt.setInt(3, subjectId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean removeAssignment(int classId, int subjectId) throws SQLException {
        String sql = "DELETE FROM class_subjects WHERE class_id = ? AND subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, classId);
            stmt.setInt(2, subjectId);
            return stmt.executeUpdate() > 0;
        }
    }
}