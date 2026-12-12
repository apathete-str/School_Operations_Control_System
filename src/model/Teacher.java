package model;

public class Teacher {
    private int teacherId;
    private String name;
    private String email; // New field
    private int specializationSubjectId;

    public Teacher(int teacherId, String name, String email, int specializationSubjectId) {
        this.teacherId = teacherId;
        this.name = name;
        this.email = email;
        this.specializationSubjectId = specializationSubjectId;
    }

    // Getters and Setters
    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getSpecializationSubjectId() { return specializationSubjectId; }
    public void setSpecializationSubjectId(int id) { this.specializationSubjectId = id; }
}