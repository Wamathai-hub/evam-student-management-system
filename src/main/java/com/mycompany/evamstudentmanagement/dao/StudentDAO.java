/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
 package com.mycompany.evamstudentmanagement.dao;
 
import com.mycompany.evamstudentmanagement.DBConnection;
import com.mycompany.evamstudentmanagement.model.Student;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // Add a new student
    public void addStudent(Student student) throws SQLException {
        // Changed admission_no → admission_number
        String sql = "INSERT INTO students (admission_number, first_name, last_name, date_of_birth, gender, class_id, parent_contact, enrollment_date) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getAdmissionNo());
            ps.setString(2, student.getFirstName());
            ps.setString(3, student.getLastName());
            ps.setDate(4, Date.valueOf(student.getDateOfBirth()));
            ps.setString(5, String.valueOf(student.getGender()));
            ps.setInt(6, student.getClassId());
            ps.setString(7, student.getParentContact());
            ps.setDate(8, Date.valueOf(student.getEnrollmentDate()));
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                student.setId(rs.getInt(1));
            }
        }
    }

    // Get all students
    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        // Changed admission_no → admission_number, and id → student_id (if that's your PK)
        String sql = "SELECT student_id, admission_number, first_name, last_name, date_of_birth, gender, class_id, parent_contact, enrollment_date FROM students ORDER BY last_name, first_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("student_id"));
                s.setAdmissionNo(rs.getString("admission_number"));
                s.setFirstName(rs.getString("first_name"));
                s.setLastName(rs.getString("last_name"));
                s.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
                s.setGender(rs.getString("gender").charAt(0));
                s.setClassId(rs.getInt("class_id"));
                s.setParentContact(rs.getString("parent_contact"));
                s.setEnrollmentDate(rs.getDate("enrollment_date").toLocalDate());
                list.add(s);
            }
        }
        return list;
    }

    // Get students by class
    public List<Student> getStudentsByClass(int classId) throws SQLException {
        List<Student> list = new ArrayList<>();
        // Changed admission_no → admission_number, id → student_id
        String sql = "SELECT student_id, admission_number, first_name, last_name, date_of_birth, gender, class_id, parent_contact, enrollment_date FROM students WHERE class_id = ? ORDER BY last_name, first_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("student_id"));
                s.setAdmissionNo(rs.getString("admission_number"));
                s.setFirstName(rs.getString("first_name"));
                s.setLastName(rs.getString("last_name"));
                s.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
                s.setGender(rs.getString("gender").charAt(0));
                s.setClassId(rs.getInt("class_id"));
                s.setParentContact(rs.getString("parent_contact"));
                s.setEnrollmentDate(rs.getDate("enrollment_date").toLocalDate());
                list.add(s);
            }
        }
        return list;
    }

    // Update a student
    public void updateStudent(Student student) throws SQLException {
        // Changed admission_no → admission_number, and WHERE clause uses student_id
        String sql = "UPDATE students SET admission_number=?, first_name=?, last_name=?, date_of_birth=?, gender=?, class_id=?, parent_contact=?, enrollment_date=? WHERE student_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getAdmissionNo());
            ps.setString(2, student.getFirstName());
            ps.setString(3, student.getLastName());
            ps.setDate(4, Date.valueOf(student.getDateOfBirth()));
            ps.setString(5, String.valueOf(student.getGender()));
            ps.setInt(6, student.getClassId());
            ps.setString(7, student.getParentContact());
            ps.setDate(8, Date.valueOf(student.getEnrollmentDate()));
            ps.setInt(9, student.getId());
            ps.executeUpdate();
        }
    }

    // Delete a student
    public void deleteStudent(int id) throws SQLException {
        // Changed id → student_id
        String sql = "DELETE FROM students WHERE student_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}