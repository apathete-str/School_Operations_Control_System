package dao;

import db.DBConnection;
import model.Teacher;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherDAO {

    public int findUserIdByUsernameOrEmail(String emailText) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, emailText);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }
        }
        return -1;
    }

    public boolean addTeacher(Teacher teacher) throws SQLException {
        String sql = "INSERT INTO teachers (teacher_id, name, email, specialization_subject_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teacher.getTeacherId());
            stmt.setString(2, teacher.getName());
            stmt.setString(3, teacher.getEmail());
            stmt.setInt(4, teacher.getSpecializationSubjectId());
            return stmt.executeUpdate() > 0;
        }
    }

    public String registerTeacherWithAccount(String email, String name, int subjectId) throws SQLException {
        String userSql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'TEACHER')";
        String teacherSql = "INSERT INTO teachers (teacher_id, name, email, specialization_subject_id) VALUES (?, ?, ?, ?)";
        
        String[] nameParts = name.trim().split("\\s+");
        String lastName = nameParts[nameParts.length - 1]; 
        String generatedPassword = lastName + "@Sub" + subjectId; 
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); 
            
            try (PreparedStatement stmt1 = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt1.setString(1, email); 
                stmt1.setString(2, generatedPassword); 
                stmt1.executeUpdate();
                
                try (ResultSet rs = stmt1.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedUserId = rs.getInt(1);
                        
                        try (PreparedStatement stmt2 = conn.prepareStatement(teacherSql)) {
                            stmt2.setInt(1, generatedUserId);
                            stmt2.setString(2, name);
                            stmt2.setString(3, email); 
                            stmt2.setInt(4, subjectId);
                            stmt2.executeUpdate();
                        }
                    }
                }
                conn.commit(); 
                return generatedPassword; 
            } catch (SQLException ex) {
                conn.rollback(); 
                throw ex;
            }
        }
    }

    // --- FIX: UPGRADED TO LEFT JOIN FOR HUMAN-READABLE SUBJECT NAMES ---
    public List<Object[]> getAllTeachers() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.teacher_id, t.name, t.email, t.specialization_subject_id, s.subject_name " +
                     "FROM teachers t " +
                     "LEFT JOIN subjects s ON t.specialization_subject_id = s.subject_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String subjectDisplay = rs.getString("subject_name");
                if (subjectDisplay == null) subjectDisplay = "None Assigned";

                list.add(new Object[]{
                    rs.getInt("teacher_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    subjectDisplay,                       // Visible Subject Name string
                    rs.getInt("specialization_subject_id") // Secret Hidden raw Integer ID key
                });
            }
        }
        return list;
    }

    // --- FIX: UPGRADED TO LEFT JOIN FOR SEARCH FILTERING ---
    public List<Object[]> searchTeachers(String keyword) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.teacher_id, t.name, t.email, t.specialization_subject_id, s.subject_name " +
                     "FROM teachers t " +
                     "LEFT JOIN subjects s ON t.specialization_subject_id = s.subject_id " +
                     "WHERE t.name LIKE ? OR t.email LIKE ? OR s.subject_name LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String subjectDisplay = rs.getString("subject_name");
                    if (subjectDisplay == null) subjectDisplay = "None Assigned";

                    list.add(new Object[]{
                        rs.getInt("teacher_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        subjectDisplay,
                        rs.getInt("specialization_subject_id")
                    });
                }
            }
        }
        return list;
    }

    public boolean updateTeacher(Teacher teacher) throws SQLException {
        String userSql = "UPDATE users SET username = ? WHERE user_id = ?";
        String teacherSql = "UPDATE teachers SET name = ?, specialization_subject_id = ? WHERE teacher_id = ?";
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement stmt1 = conn.prepareStatement(userSql)) {
                    stmt1.setString(1, teacher.getEmail());
                    stmt1.setInt(2, teacher.getTeacherId());
                    stmt1.executeUpdate();
                }
                try (PreparedStatement stmt2 = conn.prepareStatement(teacherSql)) {
                    stmt2.setString(1, teacher.getName());
                    stmt2.setInt(2, teacher.getSpecializationSubjectId());
                    stmt2.setInt(3, teacher.getTeacherId());
                    stmt2.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public boolean deleteTeacher(int teacherId) throws SQLException {
        String sql = "DELETE FROM teachers WHERE teacher_id = ?";
        String userSql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement stmt1 = conn.prepareStatement(sql)) {
                    stmt1.setInt(1, teacherId);
                    stmt1.executeUpdate();
                }
                try (PreparedStatement stmt2 = conn.prepareStatement(userSql)) {
                    stmt2.setInt(1, teacherId);
                    int res = stmt2.executeUpdate();
                    conn.commit();
                    return res > 0;
                }
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }
}