package com.brainvault.model;

import java.time.LocalDate;

/**
 * Grade entity representing a record in the grades table.
 */
public class Grade {
    private int id;
    private int studentId;
    private int subjectId;
    private int semester;
    private double marks;
    private double maxMarks;
    private String gradeLetter;
    private LocalDate examDate;

    // Joined fields (from subjects table)
    private String subjectName;
    private String subjectCode;
    private int credits;

    public Grade() {
        this.maxMarks = 100;
    }

    public Grade(int studentId, int subjectId, int semester, double marks, double maxMarks) {
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.semester = semester;
        this.marks = marks;
        this.maxMarks = maxMarks;
    }

    // Getters
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getSubjectId() { return subjectId; }
    public int getSemester() { return semester; }
    public double getMarks() { return marks; }
    public double getMaxMarks() { return maxMarks; }
    public String getGradeLetter() { return gradeLetter; }
    public LocalDate getExamDate() { return examDate; }
    public String getSubjectName() { return subjectName; }
    public String getSubjectCode() { return subjectCode; }
    public int getCredits() { return credits; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }
    public void setSemester(int semester) { this.semester = semester; }
    public void setMarks(double marks) { this.marks = marks; }
    public void setMaxMarks(double maxMarks) { this.maxMarks = maxMarks; }
    public void setGradeLetter(String gradeLetter) { this.gradeLetter = gradeLetter; }
    public void setExamDate(LocalDate examDate) { this.examDate = examDate; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }
    public void setCredits(int credits) { this.credits = credits; }

    public double getPercentage() {
        return maxMarks > 0 ? (marks / maxMarks) * 100 : 0;
    }

    @Override
    public String toString() {
        return "Grade{" +
                "studentId=" + studentId +
                ", subject='" + subjectName + '\'' +
                ", marks=" + marks + "/" + maxMarks +
                ", grade='" + gradeLetter + '\'' +
                '}';
    }
}
