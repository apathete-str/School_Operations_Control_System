package ui;

import dao.StudentPortalDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentPortalPanel extends JPanel {
    private int studentUserId;
    private StudentPortalDAO portalDAO;
    
    private DefaultTableModel batchmatesModel;
    private DefaultTableModel subjectsModel;

    public StudentPortalPanel(int studentUserId) {
        this.studentUserId = studentUserId;
        this.portalDAO = new StudentPortalDAO();
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabbedPane = new JTabbedPane();
        
        // --- TAB 1: BATCHMATES DISPLAY ---
        JPanel batchPanel = new JPanel(new BorderLayout());
        String[] batchCols = {"Batchmate Full Name"};
        batchmatesModel = new DefaultTableModel(batchCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        batchPanel.add(new JScrollPane(new JTable(batchmatesModel)), BorderLayout.CENTER);
        
        // --- TAB 2: CLASS SUBJECTS & TEACHERS ---
        JPanel subjectsPanel = new JPanel(new BorderLayout());
        String[] subCols = {"Subject / Course", "Assigned Faculty Teacher"};
        subjectsModel = new DefaultTableModel(subCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        subjectsPanel.add(new JScrollPane(new JTable(subjectsModel)), BorderLayout.CENTER);

        tabbedPane.addTab("👥 My Batchmates", batchPanel);
        tabbedPane.addTab("📚 Class Subjects & Faculty", subjectsPanel);
        add(tabbedPane, BorderLayout.CENTER);

        // Load records immediately upon initialization
        loadStudentData();
    }

    private void loadStudentData() {
        try {
            // Populate Batchmates (Names Only)
            batchmatesModel.setRowCount(0);
            List<String> batch = portalDAO.getBatchmates(studentUserId);
            for (String name : batch) {
                batchmatesModel.addRow(new Object[]{name});
            }

            // Populate Curriculum
            subjectsModel.setRowCount(0);
            List<Object[]> subjects = portalDAO.getClassSubjectsAndTeachers(studentUserId);
            for (Object[] row : subjects) {
                subjectsModel.addRow(row);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading student profile view dashboard.");
        }
    }
}