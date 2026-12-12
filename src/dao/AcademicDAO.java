package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AcademicDAO {

    // --- 1. CLASSES CORE CRUD ---
    public boolean addClass(int classId, int gradeLevel, String sectionName) throws SQLException {
        String sql = "INSERT INTO classes (class_id, grade_level, section_name) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, classId);
            stmt.setInt(2, gradeLevel);
            stmt.setString(3, sectionName);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Object[]> getAllClasses() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT class_id, grade_level, section_name FROM classes ORDER BY grade_level, section_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("class_id"),
                    rs.getInt("grade_level") + "-" + rs.getString("section_name")
                });
            }
        }
        return list;
    }

    public boolean deleteClass(int classId) throws SQLException {
        String sql = "DELETE FROM classes WHERE class_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, classId);
            return stmt.executeUpdate() > 0;
        }
    }

    // --- 2. SUBJECTS CORE CRUD ---
    public boolean addSubject(int subjectId, String subjectName) throws SQLException {
        String sql = "INSERT INTO subjects (subject_id, subject_name) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            stmt.setString(2, subjectName);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Object[]> getAllSubjects() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT subject_id, subject_name FROM subjects ORDER BY subject_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("subject_id"),
                    rs.getString("subject_name")
                });
            }
        }
        return list;
    }

    public boolean deleteSubject(int subjectId) throws SQLException {
        String sql = "DELETE FROM subjects WHERE subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            return stmt.executeUpdate() > 0;
        }
    }

    // --- 3. UTILITY COMBOBOX POPULATION LINKS ---
    public List<Object[]> getAllClassesForComboBox() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT class_id, grade_level, section_name FROM classes ORDER BY grade_level, section_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{rs.getInt("class_id"), rs.getInt("grade_level"), rs.getString("section_name")});
            }
        }
        return list;
    }

    public List<Object[]> getAllSubjectsForComboBox() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT subject_id, subject_name FROM subjects ORDER BY subject_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{rs.getInt("subject_id"), rs.getString("subject_name")});
            }
        }
        return list;
    }
}