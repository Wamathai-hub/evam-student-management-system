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
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AttendanceReportDialog extends JDialog {
    private JTextField startDateField, endDateField;
    private JTextArea reportArea;

    public AttendanceReportDialog(JFrame parent) {
        super(parent, "Attendance Report", true);
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        startDateField = new JTextField(10);
        inputPanel.add(startDateField);
        inputPanel.add(new JLabel("End Date (YYYY-MM-DD):"));
        endDateField = new JTextField(10);
        inputPanel.add(endDateField);
        JButton generateBtn = new JButton("Generate");
        generateBtn.addActionListener(e -> generateReport());
        inputPanel.add(generateBtn);
        add(inputPanel, BorderLayout.NORTH);

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        add(new JScrollPane(reportArea), BorderLayout.CENTER);
    }

    private void generateReport() {
        String startStr = startDateField.getText().trim();
        String endStr = endDateField.getText().trim();
        if (startStr.isEmpty() || endStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both start and end dates.");
            return;
        }
        LocalDate start, end;
        try {
            start = LocalDate.parse(startStr);
            end = LocalDate.parse(endStr);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date format.");
            return;
        }

        // Simple report: list attendance for each date in range (for all students)
        // For brevity, we just show a summary per date.
        StringBuilder sb = new StringBuilder();
        sb.append("Attendance Report from ").append(start).append(" to ").append(end).append("\n\n");

        LocalDate current = start;
        try {
            AttendanceDAO attDAO = new AttendanceDAO();
            StudentDAO studentDAO = new StudentDAO();
            List<Student> allStudents = studentDAO.getAllStudents();

            while (!current.isAfter(end)) {
                List<Attendance> dayAtt = attDAO.getAttendanceByDate(current);
                sb.append("Date: ").append(current).append("\n");
                for (Student s : allStudents) {
                    Attendance a = dayAtt.stream()
                            .filter(att -> att.getStudentId() == s.getId())
                            .findFirst().orElse(null);
                    String status = (a == null) ? "Not Marked" : a.getStatus();
                    sb.append("  ").append(s.getAdmissionNo()).append(" - ")
                      .append(s.getFirstName()).append(" ").append(s.getLastName())
                      .append(": ").append(status).append("\n");
                }
                sb.append("\n");
                current = current.plusDays(1);
            }
            reportArea.setText(sb.toString());
        } catch (SQLException ex) {
            reportArea.setText("Error: " + ex.getMessage());
        }
    }
}   
