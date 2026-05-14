package com.brainvault.service;

import com.brainvault.dao.StudentDAO;
import com.brainvault.model.Student;
import java.sql.SQLException;
import java.util.List;

public class StudentService {
    private final StudentDAO dao = new StudentDAO();

    public boolean addStudent(Student s) throws SQLException {
        if (s.getRollNumber() == null || s.getRollNumber().isEmpty())
            throw new IllegalArgumentException("Roll number is required");
        if (s.getName() == null || s.getName().isEmpty())
            throw new IllegalArgumentException("Name is required");
        return dao.addStudent(s);
    }

    public Student getById(int id) throws SQLException { return dao.findById(id); }
    public Student getByRollNumber(String roll) throws SQLException { return dao.findByRollNumber(roll); }
    public List<Student> getAll() throws SQLException { return dao.getAllStudents(); }
    public List<Student> search(String keyword) throws SQLException { return dao.searchStudents(keyword); }
    public boolean update(Student s) throws SQLException { return dao.updateStudent(s); }
    public boolean delete(int id) throws SQLException { return dao.deleteStudent(id); }
    public int getTotalCount() throws SQLException { return dao.getTotalCount(); }
    public int getActiveCount() throws SQLException { return dao.getActiveCount(); }
    public List<String> getDepartments() throws SQLException { return dao.getAllDepartments(); }
}
