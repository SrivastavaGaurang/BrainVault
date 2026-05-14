package com.brainvault.service;

import com.brainvault.dao.AttendanceDAO;
import com.brainvault.model.Attendance;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class AttendanceService {
    private final AttendanceDAO dao = new AttendanceDAO();

    public boolean markAttendance(Attendance a) throws SQLException {
        if (a.getDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot mark or rectify attendance for future dates.");
        }
        return dao.markAttendance(a);
    }
    public boolean bulkMark(List<Attendance> records) throws SQLException { return dao.bulkMarkAttendance(records); }
    public List<Attendance> getStudentHistory(int studentId) throws SQLException { return dao.getStudentAttendance(studentId); }
    public List<Attendance> getBySubjectAndDate(int subjectId, LocalDate date) throws SQLException { return dao.getAttendanceBySubjectAndDate(subjectId, date); }
    public Map<String, Double> getPercentage(int studentId) throws SQLException { return dao.getAttendancePercentage(studentId); }
    public double getOverallPercentage(int studentId) throws SQLException { return dao.getOverallAttendancePercentage(studentId); }
    public double getClassAverage() throws SQLException { return dao.getClassAverageAttendance(); }

    public boolean isLowAttendance(double percentage) { return percentage < 75.0; }

    public String getAttendanceStatus(double percentage) {
        if (percentage >= 90) return "Excellent";
        if (percentage >= 75) return "Good";
        if (percentage >= 60) return "Warning";
        return "Critical";
    }
}
