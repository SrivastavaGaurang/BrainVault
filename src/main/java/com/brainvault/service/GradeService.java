package com.brainvault.service;

import com.brainvault.dao.GradeDAO;
import com.brainvault.model.Grade;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class GradeService {
    private final GradeDAO dao = new GradeDAO();

    public String computeLetterGrade(double marks, double max) {
        if (max <= 0) return "F";
        double pct = (marks / max) * 100;
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B+";
        if (pct >= 60) return "B";
        if (pct >= 50) return "C";
        if (pct >= 40) return "D";
        return "F";
    }

    public boolean addGrade(Grade g) throws SQLException {
        // Validate marks
        if (g.getMaxMarks() <= 0) {
            throw new IllegalArgumentException("Max marks must be greater than 0.");
        }
        if (g.getMarks() < 0) {
            throw new IllegalArgumentException("Marks cannot be negative.");
        }
        if (g.getMarks() > g.getMaxMarks()) {
            throw new IllegalArgumentException("Marks (" + g.getMarks()
                + ") cannot exceed Max Marks (" + g.getMaxMarks() + ").");
        }
        g.setGradeLetter(computeLetterGrade(g.getMarks(), g.getMaxMarks()));
        return dao.addGrade(g);
    }

    public boolean updateGrade(Grade g) throws SQLException {
        g.setGradeLetter(computeLetterGrade(g.getMarks(), g.getMaxMarks()));
        return dao.updateGrade(g);
    }

    public boolean deleteGrade(int id) throws SQLException { return dao.deleteGrade(id); }
    public List<Grade> getFullTranscript(int studentId) throws SQLException { return dao.getStudentGrades(studentId); }
    public List<Grade> getGradesBySemester(int studentId, int semester) throws SQLException { return dao.getGradesBySemester(studentId, semester); }
    public double getGPA(int studentId, int semester) throws SQLException { return dao.calculateGPA(studentId, semester); }
    public double getCGPA(int studentId) throws SQLException { return dao.calculateCGPA(studentId); }
    public Map<Integer, Double> getGPABySemester(int studentId) throws SQLException { return dao.getGPABySemester(studentId); }
    public double getClassAverage() throws SQLException { return dao.getClassAverage(); }
}
