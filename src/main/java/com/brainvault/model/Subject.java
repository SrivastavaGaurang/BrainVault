package com.brainvault.model;

/**
 * Subject entity representing a record in the subjects table.
 */
public class Subject {
    private int id;
    private String code;
    private String name;
    private String department;
    private int credits;

    public Subject() {}

    public Subject(String code, String name, String department, int credits) {
        this.code = code;
        this.name = name;
        this.department = department;
        this.credits = credits;
    }

    // Getters
    public int getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public int getCredits() { return credits; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setCode(String code) { this.code = code; }
    public void setName(String name) { this.name = name; }
    public void setDepartment(String department) { this.department = department; }
    public void setCredits(int credits) { this.credits = credits; }

    @Override
    public String toString() {
        return code + " — " + name;
    }
}
