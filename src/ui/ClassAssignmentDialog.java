package ui;

import dao.AcademicDAO;
import dao.ClassSubjectDAO;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ClassAssignmentDialog extends JDialog {
    private JComboBox<String> cboSubject, cboTeacher;
    private JButton btnSave, btnCancel;
    private ClassSubjectDAO classSubjectDAO;
    private AcademicDAO academicDAO;
    
    private int classId;
    private Integer targetSubjectId = null; // Stays null for ADD mode, holds value for EDIT mode
    private boolean isEditMode = false;

    public ClassAssignmentDialog(Frame parent, int classId, Object[] editData) {
        super(parent, "Course Assignment Form", true);
        this.classId = classId;
        this.classSubjectDAO = new ClassSubjectDAO();
        this.academicDAO = new AcademicDAO();
        
        if (editData != null) {
            this.isEditMode = true;
            this.targetSubjectId = (int) editData[2];
        }

        setSize(380, 180);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(3, 2, 8, 8));

        add(new JLabel(" Course Subject:"));
        cboSubject = new JComboBox<>();
        add(cboSubject);

        add(new JLabel(" Qualified Faculty Teacher:"));
        cboTeacher = new JComboBox<>();
        add(cboTeacher);

        btnCancel = new JButton("Cancel");
        btnSave = new JButton("Save Assignment");
        add(btnCancel);
        add(btnSave);

        // Dynamic change listener: updates the teacher dropdown whenever a new subject is picked
        cboSubject.addActionListener(e -> {
            int selectedSubId = getSelectedId(cboSubject);
            if (selectedSubId > 0) {
                populateTeachers(selectedSubId);
            }
        });

        setupFormState(editData);

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> handleSaveAction());
    }

    private void setupFormState(Object[] editData) {
        try {
            if (isEditMode) {
                // EDIT MODE: Lock the subject dropdown since we are only changing the assigned teacher
                String subjectName = (String) editData[0];
                cboSubject.addItem(subjectName + " (ID: " + targetSubjectId + ")");
                cboSubject.setEnabled(false);
                
                populateTeachers(targetSubjectId);
                selectDropdownId(cboTeacher, (int) editData[3]);
            } else {
                // ADD MODE: Load all available curriculum subjects
                List<Object[]> subjects = academicDAO.getAllSubjectsForComboBox();
                for (Object[] s : subjects) {
                    cboSubject.addItem(s[1] + " (ID: " + s[0] + ")");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void populateTeachers(int subjectId) {
        cboTeacher.removeAllItems();
        try {
            List<Object[]> teachers = classSubjectDAO.getTeachersBySpecialization(subjectId);
            for (Object[] t : teachers) {
                cboTeacher.addItem(t[1] + " (ID: " + t[0] + ")");
            }
            if (cboTeacher.getItemCount() == 0) {
                cboTeacher.addItem("No teachers specialized in this subject! (ID: 0)");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private int getSelectedId(JComboBox<String> comboBox) {
        String item = (String) comboBox.getSelectedItem();
        if (item != null && item.contains("(ID: ")) {
            String idStr = item.substring(item.lastIndexOf("(ID: ") + 5, item.lastIndexOf(")"));
            return Integer.parseInt(idStr);
        }
        return 0;
    }

    private void selectDropdownId(JComboBox<String> comboBox, int targetId) {
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            if (comboBox.getItemAt(i).endsWith("(ID: " + targetId + ")")) {
                comboBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void handleSaveAction() {
        int subjectId = isEditMode ? targetSubjectId : getSelectedId(cboSubject);
        int teacherId = getSelectedId(cboTeacher);

        if (subjectId <= 0 || teacherId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a valid subject and specialized teacher!");
            return;
        }

        try {
            if (isEditMode) {
                classSubjectDAO.updateAssignmentTeacher(classId, subjectId, teacherId);
            } else {
                classSubjectDAO.assignSubjectToClass(classId, subjectId, teacherId);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Assignment conflict: This subject might already be assigned.");
        }
    }
}