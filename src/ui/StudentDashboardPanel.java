package ui;

import javax.swing.*;
import java.awt.*;

public class StudentDashboardPanel extends JPanel {

    public StudentDashboardPanel(JFrame parentFrame) {
        setLayout(new BorderLayout(10, 10));

        // 1. Create the base data table piece 
        StudentTablePanel tablePanel = new StudentTablePanel();

        // 2. Create the toolbar and controls,
        StudentToolbarPanel toolbarPanel = new StudentToolbarPanel(tablePanel);
        StudentControlPanel controlPanel = new StudentControlPanel(parentFrame, tablePanel);

        // 3. main canvas grid
        add(toolbarPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);
    }
}