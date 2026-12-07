/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.gui;

import com.mycompany.evamstudentmanagement.model.User;
import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {
    private final User loggedInUser;

    public MainDashboard(User user) {
        this.loggedInUser = user;
        setTitle("Student Management System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Create menu bar
        JMenuBar menuBar = new JMenuBar();

        // Student menu
        JMenu studentMenu = new JMenu("Students");
        JMenuItem addStudentItem = new JMenuItem("Add Student");
        JMenuItem viewStudentsItem = new JMenuItem("View Students");
        studentMenu.add(addStudentItem);
        studentMenu.add(viewStudentsItem);

        // Attendance menu
        JMenu attendanceMenu = new JMenu("Attendance");
        JMenuItem markAttendanceItem = new JMenuItem("Mark Attendance");
        JMenuItem viewAttendanceItem = new JMenuItem("View Attendance");
        attendanceMenu.add(markAttendanceItem);
        attendanceMenu.add(viewAttendanceItem);

        // Academic Records menu
        JMenu academicMenu = new JMenu("Academic Records");
        JMenuItem addRecordItem = new JMenuItem("Add/Edit Record");
        JMenuItem viewRecordsItem = new JMenuItem("View Records");
        academicMenu.add(addRecordItem);
        academicMenu.add(viewRecordsItem);

        // Reports menu
        JMenu reportsMenu = new JMenu("Reports");
        JMenuItem studentReportItem = new JMenuItem("Student List");
        JMenuItem attendanceReportItem = new JMenuItem("Attendance Report");
        reportsMenu.add(studentReportItem);
        reportsMenu.add(attendanceReportItem);

        // Add menus to bar
        menuBar.add(studentMenu);
        menuBar.add(attendanceMenu);
        menuBar.add(academicMenu);
        menuBar.add(reportsMenu);

        // For teachers, restrict some menus (e.g., add student might be admin only)
        if ("teacher".equals(loggedInUser.getRole())) {
            addStudentItem.setEnabled(false); // or remove entirely
            // you can also disable other admin-only features
        }

        setJMenuBar(menuBar);

        // Event listeners
        addStudentItem.addActionListener(e -> new AddStudentDialog(this).setVisible(true));
        viewStudentsItem.addActionListener(e -> new ViewStudentsDialog(this).setVisible(true));
        markAttendanceItem.addActionListener(e -> new MarkAttendanceDialog(this).setVisible(true));
        viewAttendanceItem.addActionListener(e -> new ViewAttendanceDialog(this).setVisible(true));
        addRecordItem.addActionListener(e -> new AddAcademicRecordDialog(this).setVisible(true));
        viewRecordsItem.addActionListener(e -> new ViewAcademicRecordDialog(this).setVisible(true));
        studentReportItem.addActionListener(e -> new StudentListReport(this).setVisible(true));
        attendanceReportItem.addActionListener(e -> new AttendanceReportDialog(this).setVisible(true));

        // Main content area
        JLabel welcome = new JLabel("Welcome, " + loggedInUser.getFullName() + " (" + loggedInUser.getRole() + ")",
                SwingConstants.CENTER);
        welcome.setFont(new Font("Arial", Font.BOLD, 24));
        add(welcome, BorderLayout.CENTER);
    }
}    
