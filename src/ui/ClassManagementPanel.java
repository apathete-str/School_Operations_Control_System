package ui;

import dao.AcademicDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClassManagementPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private AcademicDAO academicDAO;

    public ClassManagementPanel() {
        academicDAO = new AcademicDAO();
        setLayout(new BorderLayout(10, 10));

        // Layout Definitions (Locked to Read-Only Mode)
        String[] columns = {"Class ID", "Academic Designation (Grade-Section)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Operational Actions Row
        JPanel controlRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnCreate = new JButton("➕ Add New Class");
        JButton btnDelete = new JButton("❌ Remove Selected Class");
        controlRow.add(btnCreate);
        controlRow.add(btnDelete);
        add(controlRow, BorderLayout.SOUTH);

        btnCreate.addActionListener(e -> handleCreateAction());
        btnDelete.addActionListener(e -> handleDeleteAction());

        loadData();
    }

    public void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Object[]> entries = academicDAO.getAllClasses();
            for (Object[] row : entries) {
                tableModel.addRow(row);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void handleCreateAction() {
        JTextField id = new JTextField();
        JTextField grade = new JTextField();
        JTextField section = new JTextField();
        Object[] fields = {"Class Unique ID Code:", id, "Grade Year Level:", grade, "Section tag (e.g. A):", section};

        int opt = JOptionPane.showConfirmDialog(this, fields, "Register New Class Unit", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                academicDAO.addClass(Integer.parseInt(id.getText()), Integer.parseInt(grade.getText()), section.getText());
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Data formatting write crash: " + ex.getMessage());
            }
        }
    }

    private void handleDeleteAction() {
        int targetRow = table.getSelectedRow();
        if (targetRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an active class entry row first.");
            return;
        }
        int classId = (int) tableModel.getValueAt(targetRow, 0);
        try {
            academicDAO.deleteClass(classId);
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Delete blocked! Remove dependent students first.");
        }
    }
}