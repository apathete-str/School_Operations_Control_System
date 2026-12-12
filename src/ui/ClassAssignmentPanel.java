package ui;

import dao.AcademicDAO;
import dao.ClassSubjectDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClassAssignmentPanel extends JPanel {
    private JComboBox<String> cboClassSelector;
    private JTable table;
    private DefaultTableModel tableModel;
    
    private ClassSubjectDAO classSubjectDAO;
    private AcademicDAO academicDAO;

    public ClassAssignmentPanel() {
        classSubjectDAO = new ClassSubjectDAO();
        academicDAO = new AcademicDAO();
        setLayout(new BorderLayout(10, 10));

        // --- TOP TOOLBAR SECTION ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(new JLabel("Select Target Class Workspace:"));
        cboClassSelector = new JComboBox<>();
        topPanel.add(cboClassSelector);
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER TABLE SECTION ---
        String[] columns = {"Subject Name", "Assigned Faculty Teacher", "Secret Sub ID", "Secret Teach ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Prevent accidental inline grid changes
            }
        };
        table = new JTable(tableModel);
        table.removeColumn(table.getColumnModel().getColumn(3)); // Hide hidden tracking cells
        table.removeColumn(table.getColumnModel().getColumn(2));
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- BOTTOM ACTIONS SECTION ---
        JPanel controlRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnAdd = new JButton("➕ Assign Subject");
        JButton btnEdit = new JButton("✏️ Change Teacher");
        JButton btnDelete = new JButton("❌ Remove Assignment");
        controlRow.add(btnAdd);
        controlRow.add(btnEdit);
        controlRow.add(btnDelete);
        add(controlRow, BorderLayout.SOUTH);

        // Wire Up Interactive Events
        cboClassSelector.addActionListener(e -> refreshAssignmentsTable());
        
        btnAdd.addActionListener(e -> handleAddAssignment());
        btnEdit.addActionListener(e -> handleEditAssignment());
        btnDelete.addActionListener(e -> handleDeleteAssignment());

        initialLoadClasses();
    }

    private void initialLoadClasses() {
        cboClassSelector.removeAllItems();
        try {
            List<Object[]> classes = academicDAO.getAllClassesForComboBox();
            for (Object[] c : classes) {
                cboClassSelector.addItem(c[1] + "-" + c[2] + " (ID: " + c[0] + ")");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private int getSelectedClassId() {
        String item = (String) cboClassSelector.getSelectedItem();
        if (item != null && item.contains("(ID: ")) {
            return Integer.parseInt(item.substring(item.lastIndexOf("(ID: ") + 5, item.lastIndexOf(")")));
        }
        return 0;
    }

    public void refreshAssignmentsTable() {
        tableModel.setRowCount(0);
        int classId = getSelectedClassId();
        if (classId <= 0) return;

        try {
            List<Object[]> list = classSubjectDAO.getAssignmentsByClass(classId);
            for (Object[] row : list) {
                tableModel.addRow(row);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void handleAddAssignment() {
        int classId = getSelectedClassId();
        if (classId <= 0) return;
        
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        new ClassAssignmentDialog(parent, classId, null).setVisible(true);
        refreshAssignmentsTable();
    }

    private void handleEditAssignment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an assignment row first!");
            return;
        }
        
        int classId = getSelectedClassId();
        String subjectName = (String) tableModel.getValueAt(selectedRow, 0);
        String teacherName = (String) tableModel.getValueAt(selectedRow, 1);
        int subId = (int) tableModel.getValueAt(selectedRow, 2);
        int teachId = (int) tableModel.getValueAt(selectedRow, 3);

        Object[] editPayload = {subjectName, teacherName, subId, teachId};
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        
        new ClassAssignmentDialog(parent, classId, editPayload).setVisible(true);
        refreshAssignmentsTable();
    }

    private void handleDeleteAssignment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int classId = getSelectedClassId();
        int subId = (int) tableModel.getValueAt(selectedRow, 2);
        String subjectName = (String) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Remove " + subjectName + " assignment from this class?", 
            "Confirm Removal", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                classSubjectDAO.removeAssignment(classId, subId);
                refreshAssignmentsTable();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}