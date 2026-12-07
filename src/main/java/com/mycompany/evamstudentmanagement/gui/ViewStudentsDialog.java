/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.evamstudentmanagement.gui;

import com.mycompany.evamstudentmanagement.DBConnection;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class ViewStudentsDialog extends JDialog {
    private JTable studentTable;
    private DefaultTableModel tableModel;

    public ViewStudentsDialog(JFrame parent) {
        super(parent, "View Students", true);
        setSize(800, 500);
        setLocationRelativeTo(parent);

        // Create table model
        String[] columns = {"ID", "Admission No", "First Name", "Last Name", "Gender", "Class", "Parent Contact", "Enrollment Date"};
        tableModel = new DefaultTableModel(columns, 0);
        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        add(scrollPane, BorderLayout.CENTER);

        // Load data
        loadStudents();

        // Close button
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(closeBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadStudents() {
        tableModel.setRowCount(0); // Clear existing data

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT s.student_id, s.admission_number, s.first_name, s.last_name, s.gender, c.class_name, s.parent_contact, s.enrollment_date " +
                         "FROM students s " +
                         "LEFT JOIN classes c ON s.class_id = c.class_id " +
                         "ORDER BY s.student_id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("student_id"),
                    rs.getString("admission_number"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("gender"),
                    rs.getString("class_name"),
                    rs.getString("parent_contact"),
                    rs.getDate("enrollment_date")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}