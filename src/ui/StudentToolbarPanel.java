package ui;

import javax.swing.*;
import java.awt.*;

public class StudentToolbarPanel extends JPanel {
    private JTextField txtSearch;

    public StudentToolbarPanel(StudentTablePanel tablePanel) {
        setLayout(new FlowLayout(FlowLayout.LEFT));

        txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");

        add(new JLabel("Search Filter:"));
        add(txtSearch);
        add(btnSearch);
        add(btnRefresh);

        // Click logic hooks directly into the standalone table fragment clear methods
        btnSearch.addActionListener(e -> tablePanel.loadData(txtSearch.getText()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            tablePanel.loadData("");
        });
    }
}