package model;

public class Student {
    private int studentId;
    private String name;
    private String email;
    private String dateOfBirth; 
    private int classId;

    // Plain Constructor
    public Student(int studentId, String name, String email, String dateOfBirth, int classId) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.classId = classId;
    }

    // Dead-Simple Getters
    public int getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDateOfBirth() { return dateOfBirth; }
    public int getClassId() { return classId; }
}