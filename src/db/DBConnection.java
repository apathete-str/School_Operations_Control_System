package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Centralized credentials so you only have to set your password in ONE place
    private static final String URL = "jdbc:mysql://localhost:3306/SCHOOL?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "2006"; 

    static {
        try {
            // Explicitly loading the driver driver as per syllabus JDBC architecture
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    // Every other file will call this method to get a fresh connection line
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}