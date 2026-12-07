/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.evamstudentmanagement.dao;

import com.mycompany.evamstudentmanagement.DBConnection;
import com.mycompany.evamstudentmanagement.model.AcademicRecord;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AcademicRecordDAO {

    public void addOrUpdateRecord(AcademicRecord record) throws SQLException {
        // This method assumes the total_score is computed by the DB (GENERATED column).
        // We'll insert/update without specifying total_score.
        String sql = "INSERT INTO academic_records (student_id, term, year, subject_id, ca_score, exam_score, grade) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE ca_score = VALUES(ca_score), exam_score = VALUES(exam_score), grade = VALUES(grade)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, record.getStudentId());
            ps.setString(2, record.getTerm());
            ps.setInt(3, record.getYear());
            ps.setInt(4, record.getSubjectId());
            ps.setDouble(5, record.getCaScore());
            ps.setDouble(6, record.getExamScore());
            ps.setString(7, record.getGrade());
            ps.executeUpdate();
        }
    }

    public List<AcademicRecord> getRecordsByStudent(int studentId) throws SQLException {
        List<AcademicRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM academic_records WHERE student_id = ? ORDER BY year, term, subject_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                AcademicRecord r = new AcademicRecord();
                r.setId(rs.getInt("id"));
                r.setStudentId(rs.getInt("student_id"));
                r.setTerm(rs.getString("term"));
                r.setYear(rs.getInt("year"));
                r.setSubjectId(rs.getInt("subject_id"));
                r.setCaScore(rs.getDouble("ca_score"));
                r.setExamScore(rs.getDouble("exam_score"));
                r.setTotalScore(rs.getDouble("total_score"));
                r.setGrade(rs.getString("grade"));
                list.add(r);
            }
        }
        return list;
    }
} 
