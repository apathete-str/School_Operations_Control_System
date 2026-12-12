package ui;

import db.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminPanel extends JPanel {

    private JLabel studentCountLabel;
    private JLabel teacherCountLabel;

    public AdminPanel() {
        // Set up clean background and layout grid
        setBackground(new Color(245, 245, 245));
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 10, 20, 10);
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        // 1. Title Header
        JLabel titleLabel = new JLabel("Admin Control Center");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(new Color(51, 51, 51));
        gbc.gridy = 0;
        add(titleLabel, gbc);

        // Spacer
        gbc.gridy = 1;
        add(Box.createVerticalStrut(30), gbc);

        // 2. Student Metrics Label
        studentCountLabel = new JLabel("Total Students Registered: Loading...");
        studentCountLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        gbc.gridy = 2;
        add(studentCountLabel, gbc);

        // Spacer
        gbc.gridy = 3;
        add(Box.createVerticalStrut(20), gbc);

        // 3. Teacher Metrics Label
        teacherCountLabel = new JLabel("Total Teachers Registered: Loading...");
        teacherCountLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        gbc.gridy = 4;
        add(teacherCountLabel, gbc);

        // Spacer
        gbc.gridy = 5;
        add(Box.createVerticalStrut(40), gbc);

        // 4. Footer Guidance Text
        JLabel footerLabel = new JLabel("Use the sidebar menu to navigate.");
        footerLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        footerLabel.setForeground(new Color(102, 102, 102));
        gbc.gridy = 6;
        add(footerLabel, gbc);

        // Load metrics immediately when the panel is built
        refreshMetrics();
    }

    // Connects to the database to calculate total records dynamically
    public void refreshMetrics() {
        int studentCount = fetchCount("students");
        int teacherCount = fetchCount("teachers");

        studentCountLabel.setText("Total Students Registered: " + studentCount);
        teacherCountLabel.setText("Total Teachers Registered: " + teacherCount);
    }

    // Helper method to run an optimized database row count calculation
    private int fetchCount(String tableName) {
        // Safe string injection here since the table name is internal code, not user input
        String sql = "SELECT COUNT(*) FROM " + tableName;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1); // Grab the number result from the first column calculation
            }
        } catch (SQLException e) {
            System.err.println("Error reading metrics count for table: " + tableName);
            e.printStackTrace();
        }
        return 0; // Fallback to 0 if the database connection drops
    }
}