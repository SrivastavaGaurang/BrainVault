package com.brainvault.dao;

import com.brainvault.config.DBConnection;
import com.brainvault.model.Grade;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for Grade operations.
 */
public class GradeDAO {

    public boolean addGrade(Grade g) throws SQLException {
        String sql = "INSERT INTO grades(student_id, subject_id, semester, marks, max_marks, grade_letter, exam_date) VALUES(?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, g.getStudentId());
            ps.setInt(2, g.getSubjectId());
            ps.setInt(3, g.getSemester());
            ps.setDouble(4, g.getMarks());
            ps.setDouble(5, g.getMaxMarks());
            ps.setString(6, g.getGradeLetter());
            ps.setDate(7, g.getExamDate() != null ? Date.valueOf(g.getExamDate()) : null);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) g.setId(keys.getInt(1));
            }
            return rows == 1;
        }
    }

    public boolean updateGrade(Grade g) throws SQLException {
        String sql = "UPDATE grades SET marks=?, max_marks=?, grade_letter=?, exam_date=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, g.getMarks());
            ps.setDouble(2, g.getMaxMarks());
            ps.setString(3, g.getGradeLetter());
            ps.setDate(4, g.getExamDate() != null ? Date.valueOf(g.getExamDate()) : null);
            ps.setInt(5, g.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean deleteGrade(int id) throws SQLException {
        String sql = "DELETE FROM grades WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Grade> getStudentGrades(int studentId) throws SQLException {
        String sql = """
            SELECT g.*, s.name AS subject_name, s.code AS subject_code, s.credits
            FROM grades g
            JOIN subjects s ON g.subject_id = s.id
            WHERE g.student_id = ?
            ORDER BY g.semester, s.name
        """;
        List<Grade> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Grade> getGradesBySemester(int studentId, int semester) throws SQLException {
        String sql = """
            SELECT g.*, s.name AS subject_name, s.code AS subject_code, s.credits
            FROM grades g
            JOIN subjects s ON g.subject_id = s.id
            WHERE g.student_id = ? AND g.semester = ?
            ORDER BY s.name
        """;
        List<Grade> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public double calculateGPA(int studentId, int semester) throws SQLException {
        String sql = """
            SELECT SUM(g.marks / g.max_marks * sub.credits * 10) / SUM(sub.credits) AS gpa
            FROM grades g
            JOIN subjects sub ON g.subject_id = sub.id
            WHERE g.student_id = ? AND g.semester = ?
        """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double gpa = rs.getDouble("gpa");
                return rs.wasNull() ? 0.0 : Math.round(gpa * 100.0) / 100.0;
            }
        }
        return 0.0;
    }

    public double calculateCGPA(int studentId) throws SQLException {
        String sql = """
            SELECT SUM(g.marks / g.max_marks * sub.credits * 10) / SUM(sub.credits) AS cgpa
            FROM grades g
            JOIN subjects sub ON g.subject_id = sub.id
            WHERE g.student_id = ?
        """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double cgpa = rs.getDouble("cgpa");
                return rs.wasNull() ? 0.0 : Math.round(cgpa * 100.0) / 100.0;
            }
        }
        return 0.0;
    }

    public Map<Integer, Double> getGPABySemester(int studentId) throws SQLException {
        String sql = """
            SELECT g.semester,
                   SUM(g.marks / g.max_marks * sub.credits * 10) / SUM(sub.credits) AS gpa
            FROM grades g
            JOIN subjects sub ON g.subject_id = sub.id
            WHERE g.student_id = ?
            GROUP BY g.semester
            ORDER BY g.semester
        """;
        Map<Integer, Double> map = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                map.put(rs.getInt("semester"), Math.round(rs.getDouble("gpa") * 100.0) / 100.0);
            }
        }
        return map;
    }

    public double getClassAverage() throws SQLException {
        String sql = """
            SELECT AVG(student_avg) AS class_avg FROM (
                SELECT g.student_id, SUM(g.marks / g.max_marks * sub.credits * 10) / SUM(sub.credits) AS student_avg
                FROM grades g
                JOIN subjects sub ON g.subject_id = sub.id
                GROUP BY g.student_id
            ) AS avgs
        """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                double avg = rs.getDouble("class_avg");
                return rs.wasNull() ? 0.0 : Math.round(avg * 100.0) / 100.0;
            }
        }
        return 0.0;
    }

    private Grade mapRow(ResultSet rs) throws SQLException {
        Grade g = new Grade();
        g.setId(rs.getInt("id"));
        g.setStudentId(rs.getInt("student_id"));
        g.setSubjectId(rs.getInt("subject_id"));
        g.setSemester(rs.getInt("semester"));
        g.setMarks(rs.getDouble("marks"));
        g.setMaxMarks(rs.getDouble("max_marks"));
        g.setGradeLetter(rs.getString("grade_letter"));
        Date examDate = rs.getDate("exam_date");
        if (examDate != null) g.setExamDate(examDate.toLocalDate());
        try {
            g.setSubjectName(rs.getString("subject_name"));
            g.setSubjectCode(rs.getString("subject_code"));
            g.setCredits(rs.getInt("credits"));
        } catch (SQLException e) {
            // joined fields not present in all queries
        }
        return g;
    }
}
