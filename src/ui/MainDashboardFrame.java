package ui;

import model.User;
import javax.swing.*;
import java.awt.*;

public class MainDashboardFrame extends JFrame {
    private JPanel centerPanel;

    public MainDashboardFrame(User user) {
        setTitle("School Portal - Main Dashboard");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Convert the role enum/object to a standard String comparison block
        String role = String.valueOf(user.getRole());
        int userId = user.getUserId(); // Note: Change to user.getId() if your model uses that name instead

        if ("ADMIN".equals(role)) {
            // 1. Mount the standalone sidebar component to the left (WEST)
            add(new SidebarNavigationPanel(this), BorderLayout.WEST);

            // 2. Setup the center screen canvas area
            centerPanel = new JPanel(new BorderLayout());
            centerPanel.add(new AdminPanel(), BorderLayout.CENTER); // Opens to home view by default
            add(centerPanel, BorderLayout.CENTER);
            
        } else if ("TEACHER".equals(role)) {
            // Teachers view their dedicated dashboard across the entire window frame workspace
            add(new TeacherPortalPanel(userId), BorderLayout.CENTER);
            
        } else if ("STUDENT".equals(role)) {
            // Students view their dedicated dashboard across the entire window frame workspace
            add(new StudentPortalPanel(userId), BorderLayout.CENTER);
            
        } else {
            // Fallback safety panel for unrecognized system profiles
            JPanel errorPanel = new JPanel(new GridBagLayout());
            errorPanel.add(new JLabel("Access Denied: Unrecognized system role."));
            add(errorPanel, BorderLayout.CENTER);
        }
    }

    // Dead-simple, easy-to-debug panel switching manager (Used exclusively by the Admin Sidebar Panel)
    public void switchPanel(JPanel newPanel) {
        if (centerPanel != null) {
            centerPanel.removeAll();
            centerPanel.add(newPanel, BorderLayout.CENTER);
            centerPanel.revalidate();
            centerPanel.repaint();
        }
    }
}