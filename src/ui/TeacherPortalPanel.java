package ui;

import dao.TeacherPortalDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TeacherPortalPanel extends JPanel {
    private int teacherUserId;
    private TeacherPortalDAO teacherPortalDAO;
    
    private JComboBox<String> cboClassSelector;
    private DefaultTableModel studentTableModel;
    private DefaultTableModel classesTableModel;

    public TeacherPortalPanel(int teacherUserId) {
        this.teacherUserId = teacherUserId;
        this.teacherPortalDAO = new TeacherPortalDAO();
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabbedPane = new JTabbedPane();

        // --- PANEL 1: CLASS STUDENTS DIRECTORY ---
        JPanel rosterPanel = new JPanel(new BorderLayout(5, 5));
        
        JPanel topFilterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topFilterRow.add(new JLabel("Select Assigned Class View:"));
        cboClassSelector = new JComboBox<>();
        topFilterRow.add(cboClassSelector);
        rosterPanel.add(topFilterRow, BorderLayout.NORTH);

        String[] studentCols = {"Student Full Name", "Contact Email Address", "Date of Birth (DOB)"};
        studentTableModel = new DefaultTableModel(studentCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; } // Strict read-only lock
        };
        rosterPanel.add(new JScrollPane(new JTable(studentTableModel)), BorderLayout.CENTER);

        // --- PANEL 2: ASSIGNED CLASSES SCHEDULE LIST ---
        JPanel schedulePanel = new JPanel(new BorderLayout());
        String[] classCols = {"Class Room ID Reference", "Academic Class Designation"};
        classesTableModel = new DefaultTableModel(classCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        schedulePanel.add(new JScrollPane(new JTable(classesTableModel)), BorderLayout.CENTER);

        tabbedPane.addTab("🏫 Class Students Directory", rosterPanel);
        tabbedPane.addTab("📋 My Assigned Classes", schedulePanel);
        add(tabbedPane, BorderLayout.CENTER);

        // Wire change listener for the class drop-down combo filter box
        cboClassSelector.addActionListener(e -> refreshStudentTableSelection());

        initialLoadTeacherData();
    }

    private void initialLoadTeacherData() {
        cboClassSelector.removeAllItems();
        classesTableModel.setRowCount(0);
        try {
            List<Object[]> assignedClasses = teacherPortalDAO.getTeacherAssignedClasses(teacherUserId);
            for (Object[] c : assignedClasses) {
                // Populate the drop-down selector sub-menu choice row
                cboClassSelector.addItem(c[1] + " (ID: " + c[0] + ")");
                // Populate the master layout schedule summary list tracking view
                classesTableModel.addRow(c);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void refreshStudentTableSelection() {
        studentTableModel.setRowCount(0);
        String selection = (String) cboClassSelector.getSelectedItem();
        if (selection == null || !selection.contains("(ID: ")) return;

        try {
            int classId = Integer.parseInt(selection.substring(selection.lastIndexOf("(ID: ") + 5, selection.lastIndexOf(")")));
            List<Object[]> students = teacherPortalDAO.getStudentsByClass(classId);
            for (Object[] row : students) {
                studentTableModel.addRow(row);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}