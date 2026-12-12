package model;

public class AcademicClass {
    // 1. The Variables (Data Holders)
    private int classId;
    private int gradeLevel;
    private String sectionName;

    // 2. The Builder (Constructor)
    public AcademicClass(int classId, int gradeLevel, String sectionName) {
        this.classId = classId;
        this.gradeLevel = gradeLevel;
        this.sectionName = sectionName;
    }

    // 3. The Viewers (Getters - to read the data)
    public int getClassId() { return classId; }
    public int getGradeLevel() { return gradeLevel; }
    public String getSectionName() { return sectionName; }

    // 4. The Changers (Setters - to update the data)
    public void setClassId(int classId) { this.classId = classId; }
    public void setGradeLevel(int gradeLevel) { this.gradeLevel = gradeLevel; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }
}