/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.dao;

import com.mycompany.evamstudentmanagement.DBConnection;
import com.mycompany.evamstudentmanagement.model.Teacher;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherDAO {

    public List<Teacher> getAllTeachers() throws SQLException {
        List<Teacher> list = new ArrayList<>();
        String sql = "SELECT * FROM teachers ORDER BY last_name, first_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Teacher t = mapTeacher(rs);
                list.add(t);
            }
        }
        return list;
    }

    public Teacher getTeacherById(int id) throws SQLException {
        String sql = "SELECT * FROM teachers WHERE teacher_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapTeacher(rs);
            }
            return null;
        }
    }

    public void addTeacher(Teacher teacher) throws SQLException {
        String sql = "INSERT INTO teachers (teacher_code, first_name, last_name, subject, email, phone, qualification, created_at) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, teacher.getTeacherCode());
            ps.setString(2, teacher.getFirstName());
            ps.setString(3, teacher.getLastName());
            ps.setString(4, teacher.getSubject());
            ps.setString(5, teacher.getEmail());
            ps.setString(6, teacher.getPhone());
            ps.setString(7, teacher.getQualification());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                teacher.setId(rs.getInt(1));
            }
        }
    }

    public void updateTeacher(Teacher teacher) throws SQLException {
        String sql = "UPDATE teachers SET teacher_code=?, first_name=?, last_name=?, subject=?, email=?, phone=?, qualification=? "
                   + "WHERE teacher_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teacher.getTeacherCode());
            ps.setString(2, teacher.getFirstName());
            ps.setString(3, teacher.getLastName());
            ps.setString(4, teacher.getSubject());
            ps.setString(5, teacher.getEmail());
            ps.setString(6, teacher.getPhone());
            ps.setString(7, teacher.getQualification());
            ps.setInt(8, teacher.getId());
            ps.executeUpdate();
        }
    }

    public void deleteTeacher(int id) throws SQLException {
        String sql = "DELETE FROM teachers WHERE teacher_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Teacher mapTeacher(ResultSet rs) throws SQLException {
        Teacher t = new Teacher();
        t.setId(rs.getInt("teacher_id"));
        t.setTeacherCode(rs.getString("teacher_code"));
        t.setFirstName(rs.getString("first_name"));
        t.setLastName(rs.getString("last_name"));
        t.setSubject(rs.getString("subject"));
        t.setEmail(rs.getString("email"));
        t.setPhone(rs.getString("phone"));
        t.setQualification(rs.getString("qualification"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        return t;
    }
}
