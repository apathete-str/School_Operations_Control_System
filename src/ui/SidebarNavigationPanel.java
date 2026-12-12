package ui;

import javax.swing.*;
import java.awt.*;

public class SidebarNavigationPanel extends JPanel {

    public SidebarNavigationPanel(MainDashboardFrame frame) {
        setLayout(new GridLayout(6, 1, 5, 5));

        JLabel lblMenu = new JLabel("Main Menu", SwingConstants.CENTER);
        JButton btnHome = new JButton("Home");
        JButton btnStudents = new JButton("Manage Students");
        JButton btnTeachers = new JButton("Manage Teachers");
        JButton btnClasses = new JButton("Manage Classes");
        JButton btnLogout = new JButton("Log Out");

        add(lblMenu);
        add(btnHome);
        add(btnStudents);
        add(btnTeachers);
        add(btnClasses);
        add(btnLogout);

        // Routing actions using our master framework shell switcher
        btnHome.addActionListener(e -> frame.switchPanel(new AdminPanel()));
        
        // This will target our new fragmented dashboard container
        btnStudents.addActionListener(e -> frame.switchPanel(new StudentDashboardPanel(frame)));
        btnTeachers.addActionListener(e -> frame.switchPanel(new TeacherDashboardPanel(frame)));
        btnClasses.addActionListener(e -> frame.switchPanel(new ClassDashboardPanel()));

        btnLogout.addActionListener(e -> {
            frame.dispose();
            new LoginForm().setVisible(true); // Fixed: Changed from LoginFrame to LoginForm
        });
    }
}