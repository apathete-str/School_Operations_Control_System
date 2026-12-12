package ui;

import dao.AcademicDAO;
import dao.StudentDAO;
import model.Student;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StudentFormDialog extends JDialog {
    private JTextField txtEmail, txtName, txtDob;
    private JComboBox<String> cboClass; 
    private JButton btnSave, btnCancel;
    private StudentDAO studentDAO;
    private AcademicDAO academicDAO;
    private Student studentToEdit;

    public StudentFormDialog(Frame parent, Student studentToEdit) {
        super(parent, "Student Profile Form", true);
        this.studentDAO = new StudentDAO();
        this.academicDAO = new AcademicDAO();
        this.studentToEdit = studentToEdit;

        setSize(360, 220);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(5, 2, 6, 6));

        add(new JLabel(" Student Email (Username):"));
        txtEmail = new JTextField();
        add(txtEmail);

        add(new JLabel(" Full Name:"));
        txtName = new JTextField();
        add(txtName);

        add(new JLabel(" DOB / Password (YYYY-MM-DD):"));
        txtDob = new JTextField();
        add(txtDob);

        add(new JLabel(" Assigned Class:"));
        cboClass = new JComboBox<>();
        add(cboClass);

        btnCancel = new JButton("Cancel");
        btnSave = new JButton("Save Data");
        add(btnCancel);
        add(btnSave);

        populateClassDropdown();

        if (studentToEdit != null) {
            txtEmail.setText(studentToEdit.getEmail());
            txtEmail.setEditable(false); 
            txtName.setText(studentToEdit.getName());
            txtDob.setText(studentToEdit.getDateOfBirth());
            selectCurrentStudentClass(studentToEdit.getClassId());
        }

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> handleSaveAction());
    }

    private void populateClassDropdown() {
        cboClass.removeAllItems(); // Clear layout rows safely
        try {
            List<Object[]> classes = academicDAO.getAllClassesForComboBox();
            for (Object[] c : classes) {
                int id = (int) c[0];
                int grade = (int) c[1];
                String section = (String) c[2];
                // FIX: Removed the default unassigned string injection completely
                cboClass.addItem(grade + "-" + section + " (ID: " + id + ")");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void selectCurrentStudentClass(int currentClassId) {
        for (int i = 0; i < cboClass.getItemCount(); i++) {
            String item = cboClass.getItemAt(i);
            if (item.endsWith("(ID: " + currentClassId + ")")) {
                cboClass.setSelectedIndex(i);
                break;
            }
        }
    }

    private void handleSaveAction() {
        try {
            String email = txtEmail.getText();
            String name = txtName.getText();
            String dob = txtDob.getText();

            if (email.isEmpty() || name.isEmpty() || dob.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all fields!");
                return;
            }

            String selectedItem = (String) cboClass.getSelectedItem();
            int classId = 0;
            if (selectedItem != null && selectedItem.contains("(ID: ")) {
                String idString = selectedItem.substring(selectedItem.lastIndexOf("(ID: ") + 5, selectedItem.lastIndexOf(")"));
                classId = Integer.parseInt(idString);
            }

            if (studentToEdit == null) {
                if (studentDAO.registerStudentWithAccount(email, name, dob, classId)) {
                    JOptionPane.showMessageDialog(this, "Student Profile and Login Account Created!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create entry.");
                }
            } else {
                Student updatedStudent = new Student(studentToEdit.getStudentId(), name, email, dob, classId);
                studentDAO.updateStudent(updatedStudent);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Data writing error: " + ex.getMessage());
        }
    }
}