package ui;

import dao.StudentDAO;
import model.Student;
import javax.swing.*;
import java.awt.*;

public class StudentControlPanel extends JPanel {
    private StudentDAO studentDAO;

    public StudentControlPanel(JFrame parentFrame, StudentTablePanel tablePanel) {
        studentDAO = new StudentDAO();
        setLayout(new FlowLayout(FlowLayout.CENTER));

        JButton btnAdd = new JButton("Add Student");
        JButton btnEdit = new JButton("Edit Selected");
        JButton btnDelete = new JButton("Delete Selected");

        add(btnAdd);
        add(btnEdit);
        add(btnDelete);

        // --- ADD ACTION LINE ---
        btnAdd.addActionListener(e -> {
            new StudentFormDialog(parentFrame, null).setVisible(true);
            tablePanel.loadData(""); 
        });

        // --- EDIT ACTION LINE ---
        btnEdit.addActionListener(e -> {
            JTable table = tablePanel.getTable();
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a student row first!");
                return;
            }
            int id = (int) tablePanel.getTableModel().getValueAt(row, 0);
            String name = (String) tablePanel.getTableModel().getValueAt(row, 1);
            String email = (String) tablePanel.getTableModel().getValueAt(row, 2);
            String dob = (String) tablePanel.getTableModel().getValueAt(row, 3);
            
            // Reads the hidden primary key integer from index 5 inside the table model matrix
            int classId = (int) tablePanel.getTableModel().getValueAt(row, 5);

            Student target = new Student(id, name, email, dob, classId);
            new StudentFormDialog(parentFrame, target).setVisible(true);
            tablePanel.loadData(""); 
        });

        // --- DELETE ACTION LINE ---
        btnDelete.addActionListener(e -> {
            JTable table = tablePanel.getTable();
            int row = table.getSelectedRow();
            if (row == -1) return;
            int id = (int) tablePanel.getTableModel().getValueAt(row, 0);
            try {
                studentDAO.deleteStudent(id);
                tablePanel.loadData("");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}