package model;

public class Subject {
    // 1. The Variables (Data Holders)
    private int subjectId;
    private String subjectName;

    // 2. The Builder (Constructor)
    public Subject(int subjectId, String subjectName) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
    }

    // 3. The Viewers (Getters - to read the data)
    public int getSubjectId() { return subjectId; }
    public String getSubjectName() { return subjectName; }

    // 4. The Changers (Setters - to update the data)
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
}