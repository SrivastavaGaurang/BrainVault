package com.brainvault.model;

import java.time.LocalDate;

/**
 * Attendance entity representing a record in the attendance table.
 */
public class Attendance {
    private int id;
    private int studentId;
    private int subjectId;
    private LocalDate date;
    private String status; // PRESENT, ABSENT, LATE

    // Joined fields
    private String subjectName;
    private String studentName;

    public Attendance() {}

    public Attendance(int studentId, int subjectId, LocalDate date, String status) {
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.date = date;
        this.status = status;
    }

    // Getters
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getSubjectId() { return subjectId; }
    public LocalDate getDate() { return date; }
    public String getStatus() { return status; }
    public String getSubjectName() { return subjectName; }
    public String getStudentName() { return studentName; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setStatus(String status) { this.status = status; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    @Override
    public String toString() {
        return "Attendance{" +
                "studentId=" + studentId +
                ", subject='" + subjectName + '\'' +
                ", date=" + date +
                ", status='" + status + '\'' +
                '}';
    }
}
