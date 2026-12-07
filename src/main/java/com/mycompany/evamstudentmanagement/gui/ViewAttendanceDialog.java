/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.gui;

import com.mycompany.evamstudentmanagement.dao.AttendanceDAO;
import com.mycompany.evamstudentmanagement.dao.StudentDAO;
import com.mycompany.evamstudentmanagement.model.Attendance;
import com.mycompany.evamstudentmanagement.model.Student;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ViewAttendanceDialog extends JDialog {
    private JTextField dateField;
    private JTable table;
    private DefaultTableModel tableModel;

    public ViewAttendanceDialog(JFrame parent) {
        super(parent, "View Attendance", true);
        setSize(600, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        dateField = new JTextField(10);
        dateField.setText(LocalDate.now().toString());
        topPanel.add(dateField);
        JButton loadBtn = new JButton("Load");
        loadBtn.addActionListener(e -> loadAttendance());
        topPanel.add(loadBtn);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Admission No", "Student Name", "Status", "Remarks"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadAttendance();
    }

    private void loadAttendance() {
        String dateStr = dateField.getText().trim();
        if (dateStr.isEmpty()) return;
        LocalDate date;
        try {
            date = LocalDate.parse(dateStr);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date format.");
            return;
        }

        tableModel.setRowCount(0);
        try {
            AttendanceDAO attendanceDAO = new AttendanceDAO();
            List<Attendance> attendances = attendanceDAO.getAttendanceByDate(date);
            StudentDAO studentDAO = new StudentDAO();
            for (Attendance a : attendances) {
                Student s = studentDAO.getAllStudents().stream()
                        .filter(st -> st.getId() == a.getStudentId())
                        .findFirst()
                        .orElse(null);
                if (s != null) {
                    tableModel.addRow(new Object[]{
                            s.getAdmissionNo(),
                            s.getFirstName() + " " + s.getLastName(),
                            a.getStatus(),
                            a.getRemarks()
                    });
                } else {
                    tableModel.addRow(new Object[]{
                            "N/A", "Student not found", a.getStatus(), a.getRemarks()
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading attendance: " + ex.getMessage());
        }
    }
} 