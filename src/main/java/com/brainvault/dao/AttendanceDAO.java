package com.brainvault.dao;

import com.brainvault.config.DBConnection;
import com.brainvault.model.Attendance;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for Attendance operations.
 */
public class AttendanceDAO {

    public boolean markAttendance(Attendance a) throws SQLException {
        String sql = "INSERT INTO attendance(student_id, subject_id, date, status) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE status=VALUES(status)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getStudentId());
            ps.setInt(2, a.getSubjectId());
            ps.setDate(3, Date.valueOf(a.getDate()));
            ps.setString(4, a.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean bulkMarkAttendance(List<Attendance> records) throws SQLException {
        String sql = "INSERT INTO attendance(student_id, subject_id, date, status) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE status=VALUES(status)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            con.setAutoCommit(false);
            try {
                for (Attendance a : records) {
                    ps.setInt(1, a.getStudentId());
                    ps.setInt(2, a.getSubjectId());
                    ps.setDate(3, Date.valueOf(a.getDate()));
                    ps.setString(4, a.getStatus());
                    ps.addBatch();
                }
                int[] results = ps.executeBatch();
                con.commit();
                return results.length == records.size();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<Attendance> getStudentAttendance(int studentId) throws SQLException {
        String sql = """
            SELECT a.*, s.name AS subject_name
            FROM attendance a
            JOIN subjects s ON a.subject_id = s.id
            WHERE a.student_id = ?
            ORDER BY a.date DESC, s.name
        """;
        List<Attendance> list = new ArrayList<>();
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

    public List<Attendance> getAttendanceBySubjectAndDate(int subjectId, LocalDate date) throws SQLException {
        String sql = """
            SELECT a.*, s.name AS subject_name, st.name AS student_name
            FROM attendance a
            JOIN subjects s ON a.subject_id = s.id
            JOIN students st ON a.student_id = st.id
            WHERE a.subject_id = ? AND a.date = ?
            ORDER BY st.name
        """;
        List<Attendance> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            ps.setDate(2, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Attendance a = mapRow(rs);
                a.setStudentName(rs.getString("student_name"));
                list.add(a);
            }
        }
        return list;
    }

    public Map<String, Double> getAttendancePercentage(int studentId) throws SQLException {
        String sql = """
            SELECT sub.name AS subject,
                   SUM(CASE WHEN a.status='PRESENT' OR a.status='LATE' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS pct
            FROM attendance a
            JOIN subjects sub ON a.subject_id = sub.id
            WHERE a.student_id = ?
            GROUP BY sub.name
            ORDER BY sub.name
        """;
        Map<String, Double> map = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                map.put(rs.getString("subject"), Math.round(rs.getDouble("pct") * 10.0) / 10.0);
            }
        }
        return map;
    }

    public double getOverallAttendancePercentage(int studentId) throws SQLException {
        String sql = """
            SELECT SUM(CASE WHEN status='PRESENT' OR status='LATE' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS pct
            FROM attendance
            WHERE student_id = ?
        """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double pct = rs.getDouble("pct");
                return rs.wasNull() ? 0.0 : Math.round(pct * 10.0) / 10.0;
            }
        }
        return 0.0;
    }

    public double getClassAverageAttendance() throws SQLException {
        String sql = """
            SELECT AVG(student_pct) AS avg_pct FROM (
                SELECT student_id,
                       SUM(CASE WHEN status='PRESENT' OR status='LATE' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS student_pct
                FROM attendance
                GROUP BY student_id
            ) AS avgs
        """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                double avg = rs.getDouble("avg_pct");
                return rs.wasNull() ? 0.0 : Math.round(avg * 10.0) / 10.0;
            }
        }
        return 0.0;
    }

    public int getTotalRecords() throws SQLException {
        String sql = "SELECT COUNT(*) FROM attendance";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setId(rs.getInt("id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setSubjectId(rs.getInt("subject_id"));
        Date date = rs.getDate("date");
        if (date != null) a.setDate(date.toLocalDate());
        a.setStatus(rs.getString("status"));
        try {
            a.setSubjectName(rs.getString("subject_name"));
        } catch (SQLException e) {
            // subject_name not in all queries
        }
        return a;
    }
}
