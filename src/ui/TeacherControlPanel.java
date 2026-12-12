package ui;

import dao.TeacherDAO;
import model.Teacher;
import javax.swing.*;
import java.awt.*;

public class TeacherControlPanel extends JPanel {
    private TeacherDAO teacherDAO;

    public TeacherControlPanel(JFrame parentFrame, TeacherTablePanel tablePanel) {
        teacherDAO = new TeacherDAO();
        setLayout(new FlowLayout(FlowLayout.CENTER));

        JButton btnAdd = new JButton("Add Teacher");
        JButton btnEdit = new JButton("Edit Selected");
        JButton btnDelete = new JButton("Delete Selected");

        add(btnAdd);
        add(btnEdit);
        add(btnDelete);

        btnAdd.addActionListener(e -> {
            new TeacherFormDialog(parentFrame, null).setVisible(true);
            tablePanel.loadData(""); 
        });

        btnEdit.addActionListener(e -> {
            JTable table = tablePanel.getTable();
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a teacher row first!");
                return;
            }
            int id = (int) tablePanel.getTableModel().getValueAt(row, 0);
            String name = (String) tablePanel.getTableModel().getValueAt(row, 1);
            String email = (String) tablePanel.getTableModel().getValueAt(row, 2);
            
            // FIX: Reads the hidden primary key integer from index 4 inside the table model data matrix
            int subjectId = (int) tablePanel.getTableModel().getValueAt(row, 4);

            Teacher target = new Teacher(id, name, email, subjectId);
            new TeacherFormDialog(parentFrame, target).setVisible(true);
            tablePanel.loadData(""); 
        });

        btnDelete.addActionListener(e -> {
            JTable table = tablePanel.getTable();
            int row = table.getSelectedRow();
            if (row == -1) return;
            int id = (int) tablePanel.getTableModel().getValueAt(row, 0);
            try {
                teacherDAO.deleteTeacher(id);
                tablePanel.loadData("");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}