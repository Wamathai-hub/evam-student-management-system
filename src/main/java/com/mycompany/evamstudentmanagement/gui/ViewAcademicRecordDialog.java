/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.gui;

import com.mycompany.evamstudentmanagement.dao.AcademicRecordDAO;
import com.mycompany.evamstudentmanagement.dao.StudentDAO;
import com.mycompany.evamstudentmanagement.model.AcademicRecord;
import com.mycompany.evamstudentmanagement.model.Student;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ViewAcademicRecordDialog extends JDialog {
    private JComboBox<Student> studentCombo;
    private JTable table;
    private DefaultTableModel tableModel;

    public ViewAcademicRecordDialog(JFrame parent) {
        super(parent, "View Academic Record", true);
        setSize(700, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Student:"));
        studentCombo = new JComboBox<>();
        loadStudents();
        studentCombo.addActionListener(e -> loadRecords());
        topPanel.add(studentCombo);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Term", "Year", "Subject", "CA", "Exam", "Total", "Grade"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadStudents() {
        try {
            StudentDAO studentDAO = new StudentDAO();
            List<Student> students = studentDAO.getAllStudents();
            for (Student s : students) {
                studentCombo.addItem(s);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
        }
    }

    private void loadRecords() {
        Student selected = (Student) studentCombo.getSelectedItem();
        if (selected == null) return;
        tableModel.setRowCount(0);
        try {
            AcademicRecordDAO dao = new AcademicRecordDAO();
            List<AcademicRecord> records = dao.getRecordsByStudent(selected.getId());
            for (AcademicRecord r : records) {
                // Subject name would ideally come from subjects table; here we use dummy
                String subject = "Subject ID " + r.getSubjectId();
                tableModel.addRow(new Object[]{
                        r.getTerm(),
                        r.getYear(),
                        subject,
                        r.getCaScore(),
                        r.getExamScore(),
                        r.getTotalScore(),
                        r.getGrade()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading records: " + ex.getMessage());
        }
    }
}    
