/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.dao;

import com.mycompany.evamstudentmanagement.DBConnection;
import com.mycompany.evamstudentmanagement.model.Subject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {

    public List<Subject> getAllSubjects() throws SQLException {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT * FROM subjects ORDER BY subject_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Subject s = new Subject();
                s.setId(rs.getInt("id"));
                s.setSubjectName(rs.getString("subject_name"));
                int classId = rs.getInt("class_id");
                s.setClassId(rs.wasNull() ? null : classId);
                list.add(s);
            }
        }
        return list;
    }

    public List<Subject> getSubjectsByClass(int classId) throws SQLException {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE class_id = ? OR class_id IS NULL ORDER BY subject_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Subject s = new Subject();
                s.setId(rs.getInt("id"));
                s.setSubjectName(rs.getString("subject_name"));
                int cid = rs.getInt("class_id");
                s.setClassId(rs.wasNull() ? null : cid);
                list.add(s);
            }
        }
        return list;
    }

    public void addSubject(Subject subject) throws SQLException {
        String sql = "INSERT INTO subjects (subject_name, class_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, subject.getSubjectName());
            if (subject.getClassId() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, subject.getClassId());
            }
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                subject.setId(rs.getInt(1));
            }
        }
    }

    public void updateSubject(Subject subject) throws SQLException {
        String sql = "UPDATE subjects SET subject_name = ?, class_id = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subject.getSubjectName());
            if (subject.getClassId() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, subject.getClassId());
            }
            ps.setInt(3, subject.getId());
            ps.executeUpdate();
        }
    }

    public void deleteSubject(int id) throws SQLException {
        String sql = "DELETE FROM subjects WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}