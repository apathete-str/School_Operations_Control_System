package ui;

import dao.AcademicDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SubjectManagementPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private AcademicDAO academicDAO;

    public SubjectManagementPanel() {
        academicDAO = new AcademicDAO();
        setLayout(new BorderLayout(10, 10));

        String[] columns = {"Subject Code ID", "Course Topic Label Name"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controlRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnCreate = new JButton("➕ Add New Subject");
        JButton btnDelete = new JButton("❌ Remove Selected Subject");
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
            List<Object[]> entries = academicDAO.getAllSubjects();
            for (Object[] row : entries) {
                tableModel.addRow(row);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void handleCreateAction() {
        JTextField id = new JTextField();
        JTextField name = new JTextField();
        Object[] fields = {"Subject Code ID Number:", id, "Course Field Description Name:", name};

        int opt = JOptionPane.showConfirmDialog(this, fields, "Define New Curriculum Subject", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                academicDAO.addSubject(Integer.parseInt(id.getText()), name.getText());
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Data formatting write crash: " + ex.getMessage());
            }
        }
    }

    private void handleDeleteAction() {
        int targetRow = table.getSelectedRow();
        if (targetRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an active subject entry row first.");
            return;
        }
        int subjectId = (int) tableModel.getValueAt(targetRow, 0);
        try {
            academicDAO.deleteSubject(subjectId);
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Delete blocked! Remove dependent faculty link tracks first.");
        }
    }
}