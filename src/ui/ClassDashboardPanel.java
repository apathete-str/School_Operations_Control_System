package ui;

import javax.swing.*;
import java.awt.*;

public class ClassDashboardPanel extends JPanel {

    public ClassDashboardPanel() {
        setLayout(new BorderLayout(5, 5));

        JLabel lblHeader = new JLabel("Curriculum & Institutional Structuring", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 16));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        add(lblHeader, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        ClassManagementPanel classSection = new ClassManagementPanel();
        SubjectManagementPanel subjectSection = new SubjectManagementPanel();
        ClassAssignmentPanel assignmentSection = new ClassAssignmentPanel(); // Our new view panel

        tabbedPane.addTab("🏫 Institutional Classes Registry", classSection);
        tabbedPane.addTab("📚 Course Fields & Subjects", subjectSection);
        tabbedPane.addTab("🔗 Class Subject Assignments", assignmentSection); // Mounted here

        // Refreshes the active tab data whenever the admin clicks between them
        tabbedPane.addChangeListener(e -> {
            int selectedTab = tabbedPane.getSelectedIndex();
            if (selectedTab == 0) {
                classSection.loadData();
            } else if (selectedTab == 1) {
                subjectSection.loadData();
            } else if (selectedTab == 2) {
                assignmentSection.refreshAssignmentsTable();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }
}