/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

 package com.mycompany.evamstudentmanagement.dao;

import com.mycompany.evamstudentmanagement.DBConnection;
import com.mycompany.evamstudentmanagement.model.ClassModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClassDAO {

    public List<ClassModel> getAllClasses() throws SQLException {
        List<ClassModel> list = new ArrayList<>();
        String sql = "SELECT * FROM classes ORDER BY class_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ClassModel c = new ClassModel();
                c.setId(rs.getInt("class_id"));
                c.setClassName(rs.getString("class_name"));
                list.add(c);
            }
        }
        return list;
    }

    public ClassModel getClassById(int id) throws SQLException {
        String sql = "SELECT * FROM classes WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                ClassModel c = new ClassModel();
                c.setId(rs.getInt("class_id"));
                c.setClassName(rs.getString("class_name"));
                return c;
            }
            return null;
        }
    }
}   