package ui;

import dao.StudentDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentTablePanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private StudentDAO studentDAO;

    public StudentTablePanel() {
        studentDAO = new StudentDAO();
        setLayout(new BorderLayout());

        String[] columns = {"Student ID", "Name", "Email", "Date of Birth (DOB)", "Class (Grade/Section)", "Secret Class ID"};
        
        // FIX: Overriding this method completely blocks manual typing inside table cells
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // This makes every single cell 100% read-only!
            }
        };
        
        table = new JTable(tableModel);
        
        // Hide the secret ID storage column from user view
        table.removeColumn(table.getColumnModel().getColumn(5));
        
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadData(""); 
    }

    public void loadData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Object[]> list = keyword.isEmpty() ? studentDAO.getAllStudents() : studentDAO.searchStudents(keyword);
            for (Object[] row : list) {
                tableModel.addRow(row); 
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public JTable getTable() { return table; }
    public DefaultTableModel getTableModel() { return tableModel; }
}