package ui;

import javax.swing.*;
import java.awt.*;

public class TeacherToolbarPanel extends JPanel {
    private JTextField txtSearch;

    public TeacherToolbarPanel(TeacherTablePanel tablePanel) {
        setLayout(new FlowLayout(FlowLayout.LEFT));

        txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");

        add(new JLabel("Search Teachers:"));
        add(txtSearch);
        add(btnSearch);
        add(btnRefresh);

        btnSearch.addActionListener(e -> tablePanel.loadData(txtSearch.getText()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            tablePanel.loadData("");
        });
    }
}