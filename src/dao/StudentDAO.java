package dao;

import db.DBConnection;
import model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // --- 1. ACCOUNT ID LOOKUP ---
    // Looks up the account user_id from the users table using the email string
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

    // --- 2. RAW CREATE (Save a profile linked to an existing ID) ---
    public boolean addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (student_id, name, email, date_of_birth, class_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, student.getStudentId());
            stmt.setString(2, student.getName());
            stmt.setString(3, student.getEmail());
            stmt.setString(4, student.getDateOfBirth());
            stmt.setInt(5, student.getClassId());
            return stmt.executeUpdate() > 0;
        }
    }

    // --- 3. DUAL-INSERT TRANSACTION (Automated UI Registration) ---
    // Creates the login account first (DOB as password), grabs the new ID, and creates the student profile
    public boolean registerStudentWithAccount(String email, String name, String dob, int classId) throws SQLException {
        String userSql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'STUDENT')";
        String studentSql = "INSERT INTO students (student_id, name, email, date_of_birth, class_id) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // Hold save until both queries finish successfully
            
            try (PreparedStatement stmt1 = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt1.setString(1, email);
                stmt1.setString(2, dob); // Setting the Date of Birth as their initial login password
                stmt1.executeUpdate();
                
                try (ResultSet rs = stmt1.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        
                        // Insert profile using the new generated key
                        try (PreparedStatement stmt2 = conn.prepareStatement(studentSql)) {
                            stmt2.setInt(1, generatedId);
                            stmt2.setString(2, name);
                            stmt2.setString(3, email); 
                            stmt2.setString(4, dob);
                            stmt2.setInt(5, classId);
                            stmt2.executeUpdate();
                        }
                    }
                }
                conn.commit(); // Save changes permanently to both tables
                return true;
            } catch (SQLException ex) {
                conn.rollback(); // Undo everything if something goes wrong
                throw ex;
            }
        }
    }

    // --- 4. READ ALL (With LEFT JOIN for Grade-Section text strings) ---
    public List<Object[]> getAllStudents() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.student_id, s.name, s.email, s.date_of_birth, s.class_id, c.grade_level, c.section_name " +
                     "FROM students s " +
                     "LEFT JOIN classes c ON s.class_id = c.class_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int grade = rs.getInt("grade_level");
                String section = rs.getString("section_name");
                String classDisplay = (section != null) ? (grade + "-" + section) : "Not Assigned";

                list.add(new Object[]{
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("date_of_birth"),
                    classDisplay,             
                    rs.getInt("class_id")     
                });
            }
        }
        return list;
    }

    // --- 5. SEARCH (With LEFT JOIN filters) ---
    public List<Object[]> searchStudents(String keyword) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.student_id, s.name, s.email, s.date_of_birth, s.class_id, c.grade_level, c.section_name " +
                     "FROM students s " +
                     "LEFT JOIN classes c ON s.class_id = c.class_id " +
                     "WHERE s.name LIKE ? OR s.email LIKE ? OR s.date_of_birth LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int grade = rs.getInt("grade_level");
                    String section = rs.getString("section_name");
                    String classDisplay = (section != null) ? (grade + "-" + section) : "Not Assigned";

                    list.add(new Object[]{
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("date_of_birth"),
                        classDisplay,
                        rs.getInt("class_id")
                    });
                }
            }
        }
        return list;
    }

    // --- 6. UPDATE ---
    public boolean updateStudent(Student student) throws SQLException {
        String sql = "UPDATE students SET name = ?, email = ?, date_of_birth = ?, class_id = ? WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, student.getName());
            stmt.setString(2, student.getEmail());
            stmt.setString(3, student.getDateOfBirth());
            stmt.setInt(4, student.getClassId());
            stmt.setInt(5, student.getStudentId());
            return stmt.executeUpdate() > 0;
        }
    }

    // --- 7. DELETE ---
 // --- 7. CASCADE DELETE TRANSACTION ---
 // Wipes the profile from the students table first, then destroys their core login credentials
 public boolean deleteStudent(int studentId) throws SQLException {
     String deleteStudentSql = "DELETE FROM students WHERE student_id = ?";
     String deleteUserSql = "DELETE FROM users WHERE user_id = ?";
     
     try (Connection conn = DBConnection.getConnection()) {
         conn.setAutoCommit(false); // Pause auto-save to ensure both steps complete together
         
         try {
             // Step 1: Delete from student profile first (resolves foreign key constraints)
             try (PreparedStatement stmt1 = conn.prepareStatement(deleteStudentSql)) {
                 stmt1.setInt(1, studentId);
                 stmt1.executeUpdate();
             }
             
             // Step 2: Delete from core users table second (student_id matches user_id)
             try (PreparedStatement stmt2 = conn.prepareStatement(deleteUserSql)) {
                 stmt2.setInt(1, studentId);
                 int rowsAffected = stmt2.executeUpdate();
                 
                 conn.commit(); // Permanently save changes
                 return rowsAffected > 0;
             }
         } catch (SQLException ex) {
             conn.rollback(); // Undo everything if a step fails
             throw ex;
         }
     }
 }
}