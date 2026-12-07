/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.model;

public class AcademicRecord {
    private int id;
    private int studentId;
    private String term;       // e.g., "Term 1", "Term 2"
    private int year;
    private int subjectId;
    private double caScore;
    private double examScore;
    private double totalScore; // computed from ca+exam
    private String grade;      // optional

    // Constructors
    public AcademicRecord() {}

    public AcademicRecord(int id, int studentId, String term, int year, int subjectId,
                          double caScore, double examScore, double totalScore, String grade) {
        this.id = id;
        this.studentId = studentId;
        this.term = term;
        this.year = year;
        this.subjectId = subjectId;
        this.caScore = caScore;
        this.examScore = examScore;
        this.totalScore = totalScore;
        this.grade = grade;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getSubjectId() { return subjectId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }

    public double getCaScore() { return caScore; }
    public void setCaScore(double caScore) { this.caScore = caScore; }

    public double getExamScore() { return examScore; }
    public void setExamScore(double examScore) { this.examScore = examScore; }

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
}