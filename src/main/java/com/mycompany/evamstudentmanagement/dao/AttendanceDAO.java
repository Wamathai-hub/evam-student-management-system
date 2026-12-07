/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
 package com.mycompany.evamstudentmanagement.dao;

import com.mycompany.evamstudentmanagement.DBConnection;
import com.mycompany.evamstudentmanagement.model.Attendance;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public void markAttendance(Attendance attendance) throws SQLException {
        // Insert or update (using ON DUPLICATE KEY UPDATE)
        String sql = "INSERT INTO attendance (student_id, date, status, remarks) VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attendance.getStudentId());
            ps.setDate(2, Date.valueOf(attendance.getDate()));
            ps.setString(3, attendance.getStatus());
            ps.setString(4, attendance.getRemarks());
            ps.executeUpdate();
        }
    }

    public List<Attendance> getAttendanceByDate(LocalDate date) throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE date = ? ORDER BY student_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Attendance a = new Attendance();
                a.setId(rs.getInt("id"));
                a.setStudentId(rs.getInt("student_id"));
                a.setDate(rs.getDate("date").toLocalDate());
                a.setStatus(rs.getString("status"));
                a.setRemarks(rs.getString("remarks"));
                list.add(a);
            }
        }
        return list;
    }

    public Attendance getAttendance(int studentId, LocalDate date) throws SQLException {
        String sql = "SELECT * FROM attendance WHERE student_id = ? AND date = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setDate(2, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Attendance a = new Attendance();
                a.setId(rs.getInt("id"));
                a.setStudentId(rs.getInt("student_id"));
                a.setDate(rs.getDate("date").toLocalDate());
                a.setStatus(rs.getString("status"));
                a.setRemarks(rs.getString("remarks"));
                return a;
            }
            return null;
        }
    }
}   
