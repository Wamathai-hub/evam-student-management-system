/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.gui;

import com.mycompany.evamstudentmanagement.dao.AttendanceDAO;
import com.mycompany.evamstudentmanagement.dao.ClassDAO;
import com.mycompany.evamstudentmanagement.dao.StudentDAO;
import com.mycompany.evamstudentmanagement.model.Attendance;
import com.mycompany.evamstudentmanagement.model.ClassModel;
import com.mycompany.evamstudentmanagement.model.Student;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MarkAttendanceDialog extends JDialog {
    private JComboBox<ClassModel> classCombo;
    private JTextField dateField;
    private JPanel studentsPanel;
    private java.util.List<Student> currentStudents;
    private java.util.List<JComboBox<String>> statusCombos;

    public MarkAttendanceDialog(JFrame parent) {
        super(parent, "Mark Attendance", true);
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Input panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Class:"));
        classCombo = new JComboBox<>();
        loadClasses();
        classCombo.addActionListener(e -> loadStudentsForClass());
        inputPanel.add(classCombo);

        inputPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        dateField = new JTextField(10);
        dateField.setText(LocalDate.now().toString());
        inputPanel.add(dateField);

        JButton loadBtn = new JButton("Load");
        loadBtn.addActionListener(e -> loadStudentsForClass());
        inputPanel.add(loadBtn);

        add(inputPanel, BorderLayout.NORTH);

        // Students panel (will hold rows)
        studentsPanel = new JPanel();
        studentsPanel.setLayout(new BoxLayout(studentsPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(studentsPanel);
        add(scroll, BorderLayout.CENTER);

        // Save button
        JButton saveBtn = new JButton("Save Attendance");
        saveBtn.addActionListener(e -> saveAttendance());
        add(saveBtn, BorderLayout.SOUTH);
    }

    private void loadClasses() {
        try {
            ClassDAO classDAO = new ClassDAO();
            List<ClassModel> classes = classDAO.getAllClasses();
            for (ClassModel c : classes) {
                classCombo.addItem(c);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading classes: " + ex.getMessage());
        }
    }

    private void loadStudentsForClass() {
        ClassModel selectedClass = (ClassModel) classCombo.getSelectedItem();
        if (selectedClass == null) return;

        try {
            StudentDAO studentDAO = new StudentDAO();
            currentStudents = studentDAO.getStudentsByClass(selectedClass.getId());
            studentsPanel.removeAll();
            statusCombos = new java.util.ArrayList<>();

            for (Student s : currentStudents) {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
                row.add(new JLabel(s.getAdmissionNo() + " - " + s.getFirstName() + " " + s.getLastName()));
                JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Present", "Absent", "Late"});
                // Try to load existing attendance for this date
                loadExistingStatus(s.getId(), statusCombo);
                row.add(statusCombo);
                studentsPanel.add(row);
                statusCombos.add(statusCombo);
            }
            studentsPanel.revalidate();
            studentsPanel.repaint();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
        }
    }

    private void loadExistingStatus(int studentId, JComboBox<String> statusCombo) {
        String dateStr = dateField.getText().trim();
        if (dateStr.isEmpty()) return;
        try {
            LocalDate date = LocalDate.parse(dateStr);
            AttendanceDAO attendanceDAO = new AttendanceDAO();
            Attendance att = attendanceDAO.getAttendance(studentId, date);
            if (att != null) {
                statusCombo.setSelectedItem(att.getStatus());
            }
        } catch (Exception ex) {
            // ignore parsing errors
        }
    }

    private void saveAttendance() {
        if (currentStudents == null || currentStudents.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students to mark attendance for.");
            return;
        }
        String dateStr = dateField.getText().trim();
        LocalDate date;
        try {
            date = LocalDate.parse(dateStr);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD");
            return;
        }

        try {
            AttendanceDAO attendanceDAO = new AttendanceDAO();
            for (int i = 0; i < currentStudents.size(); i++) {
                Student s = currentStudents.get(i);
                String status = (String) statusCombos.get(i).getSelectedItem();
                Attendance att = new Attendance();
                att.setStudentId(s.getId());
                att.setDate(date);
                att.setStatus(status);
                att.setRemarks(null); // optional
                attendanceDAO.markAttendance(att);
            }
            JOptionPane.showMessageDialog(this, "Attendance saved successfully!");
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving attendance: " + ex.getMessage());
        }
    }
}  