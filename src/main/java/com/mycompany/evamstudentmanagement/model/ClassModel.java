/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.model;

public class ClassModel {
    private int id;
    private String className;
    private String section;
    private Integer teacherId;
    private String academicYear;

    // Constructors (if any)
    public ClassModel() {}

    public ClassModel(int id, String className) {
        this.id = id;
        this.className = className;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    // THIS IS THE KEY: Override toString() to display the class name
    @Override
    public String toString() {
        // Show only the class name, or include section if you want
        return className;
        // If you want to include section: return className + (section != null ? " " + section : "");
    }
}
    