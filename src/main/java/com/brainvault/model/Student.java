package com.brainvault.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Student entity representing a record in the students table.
 */
public class Student {
    private int id;
    private String rollNumber;
    private String name;
    private String email;
    private String phone;
    private LocalDate dob;
    private String gender;
    private String address;
    private String department;
    private int batchYear;
    private String photoPath;
    private String status;
    private LocalDateTime createdAt;

    public Student() {}

    public Student(String rollNumber, String name, String email, String phone,
                   LocalDate dob, String gender, String department, int batchYear) {
        this.rollNumber = rollNumber;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.gender = gender;
        this.department = department;
        this.batchYear = batchYear;
        this.status = "ACTIVE";
    }

    // Getters
    public int getId() { return id; }
    public String getRollNumber() { return rollNumber; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDate getDob() { return dob; }
    public String getGender() { return gender; }
    public String getAddress() { return address; }
    public String getDepartment() { return department; }
    public int getBatchYear() { return batchYear; }
    public String getPhotoPath() { return photoPath; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setDob(LocalDate dob) { this.dob = dob; }
    public void setGender(String gender) { this.gender = gender; }
    public void setAddress(String address) { this.address = address; }
    public void setDepartment(String department) { this.department = department; }
    public void setBatchYear(int batchYear) { this.batchYear = batchYear; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", rollNumber='" + rollNumber + '\'' +
                ", name='" + name + '\'' +
                ", department='" + department + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
