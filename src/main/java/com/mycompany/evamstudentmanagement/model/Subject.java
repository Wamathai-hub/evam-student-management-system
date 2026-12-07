/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.model;

public class Subject {
    private int id;
    private String subjectName;
    private Integer classId; // can be null if subject is not tied to a specific class

    public Subject() {}

    public Subject(int id, String subjectName, Integer classId) {
        this.id = id;
        this.subjectName = subjectName;
        this.classId = classId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }

    @Override
    public String toString() {
        return subjectName; // for display in combo boxes
    }
}  
