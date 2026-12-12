package ui;

import dao.AcademicDAO;
import dao.TeacherDAO;
import model.Teacher;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TeacherFormDialog extends JDialog {
    private JTextField txtEmail, txtName;
    private JComboBox<String> cboSubject; // Replaced JTextField with a clean dropdown menu
    private JButton btnSave, btnCancel;
    private TeacherDAO teacherDAO;
    private AcademicDAO academicDAO;
    private Teacher teacherToEdit;

    public TeacherFormDialog(Frame parent, Teacher teacherToEdit) {
        super(parent, "Teacher Profile Form", true);
        this.teacherDAO = new TeacherDAO();
        this.academicDAO = new AcademicDAO();
        this.teacherToEdit = teacherToEdit;

        setSize(360, 200);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(4, 2, 6, 6)); 

        add(new JLabel(" Teacher Email (Username):"));
        txtEmail = new JTextField();
        add(txtEmail);

        add(new JLabel(" Full Name:"));
        txtName = new JTextField();
        add(txtName);

        add(new JLabel(" Specialization Subject:"));
        cboSubject = new JComboBox<>();
        add(cboSubject);

        btnCancel = new JButton("Cancel");
        btnSave = new JButton("Save Data");
        add(btnCancel);
        add(btnSave);

        // --- POPULATE SUBJECT DROPDOWN ---
        populateSubjectDropdown();

        if (teacherToEdit != null) {
            txtEmail.setText(teacherToEdit.getEmail());
            txtEmail.setEditable(false); 
            txtName.setText(teacherToEdit.getName());
            
            // Auto-select the teacher's current subject when editing
            selectCurrentTeacherSubject(teacherToEdit.getSpecializationSubjectId());
        }

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> handleSaveAction());
    }

    // Connects to the database to fetch active courses
    private void populateSubjectDropdown() {
        cboSubject.removeAllItems();
        try {
            List<Object[]> subjects = academicDAO.getAllSubjectsForComboBox();
            for (Object[] s : subjects) {
                int id = (int) s[0];
                String name = (String) s[1];
                // Formats the selection cleanly: e.g., "Computer Science (ID: 11)"
                cboSubject.addItem(name + " (ID: " + id + ")");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Loops options to match primary key index when opening an edit window
    private void selectCurrentTeacherSubject(int currentSubjectId) {
        for (int i = 0; i < cboSubject.getItemCount(); i++) {
            String item = cboSubject.getItemAt(i);
            if (item.endsWith("(ID: " + currentSubjectId + ")")) {
                cboSubject.setSelectedIndex(i);
                break;
            }
        }
    }

    private void handleSaveAction() {
        try {
            String email = txtEmail.getText();
            String name = txtName.getText();

            if (email.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all fields!");
                return;
            }

            // --- STRIP OUT THE INTEGER ID FROM DROPDOWN SELECTION ---
            String selectedItem = (String) cboSubject.getSelectedItem();
            int subjectId = 0;
            if (selectedItem != null && selectedItem.contains("(ID: ")) {
                String idString = selectedItem.substring(selectedItem.lastIndexOf("(ID: ") + 5, selectedItem.lastIndexOf(")"));
                subjectId = Integer.parseInt(idString);
            }

            if (teacherToEdit == null) {
                // ADD MODE: Auto-generates password transaction securely
                String generatedPass = teacherDAO.registerTeacherWithAccount(email, name, subjectId);
                
                JOptionPane.showMessageDialog(this, 
                    "Teacher Account Configured!\n\n" +
                    "Username: " + email + "\n" +
                    "Default Password: " + generatedPass, 
                    "Registration Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                // EDIT MODE: Update core rows
                Teacher updatedTeacher = new Teacher(teacherToEdit.getTeacherId(), name, email, subjectId);
                teacherDAO.updateTeacher(updatedTeacher);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Data writing error: " + ex.getMessage());
        }
    }
}