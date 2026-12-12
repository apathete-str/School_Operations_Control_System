package ui;

import dao.TeacherDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TeacherTablePanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private TeacherDAO teacherDAO;
    private String currentKeyword = ""; 

    public TeacherTablePanel() {
        teacherDAO = new TeacherDAO();
        setLayout(new BorderLayout());

        // FIX: Replaced Specialization Subject ID header with descriptive visible column layout array
        String[] columns = {"Teacher ID", "Full Name", "Email Address", "Specialization Subject", "Secret Subject ID"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Preserve read-only protection status lock
            }
        };
        table = new JTable(tableModel);

        // Hide the 4th index column (Secret Subject ID) from plain sight
        table.removeColumn(table.getColumnModel().getColumn(4));

        // --- DYNAMIC SEARCH HIGHLIGHT ENGINE ---
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    if (!currentKeyword.isEmpty() && value != null 
                            && value.toString().toLowerCase().contains(currentKeyword.toLowerCase())) {
                        c.setBackground(new Color(255, 235, 156)); 
                        c.setForeground(new Color(120, 80, 0));    
                        setFont(getFont().deriveFont(Font.BOLD));  
                    } else {
                        c.setBackground(row % 2 == 0 ? table.getBackground() : new Color(245, 247, 250));
                        c.setForeground(table.getForeground());
                    }
                }
                return c;
            }
        });
        
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadData(""); 
    }

    public void loadData(String keyword) {
        this.currentKeyword = keyword.trim(); 
        tableModel.setRowCount(0);
        try {
            List<Object[]> list = currentKeyword.isEmpty() ? teacherDAO.getAllTeachers() : teacherDAO.searchTeachers(currentKeyword);
            for (Object[] row : list) {
                tableModel.addRow(row); // Directly appends matrix layouts cleanly
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        table.repaint(); 
    }

    public JTable getTable() { return table; }
    public DefaultTableModel getTableModel() { return tableModel; }
}