package ui;

import javax.swing.*;
import java.awt.*;

public class TeacherDashboardPanel extends JPanel {

    public TeacherDashboardPanel(JFrame parentFrame) {
        setLayout(new BorderLayout(10, 10));

        TeacherTablePanel tablePanel = new TeacherTablePanel();
        TeacherToolbarPanel toolbarPanel = new TeacherToolbarPanel(tablePanel);
        TeacherControlPanel controlPanel = new TeacherControlPanel(parentFrame, tablePanel);

        add(toolbarPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);
    }
}