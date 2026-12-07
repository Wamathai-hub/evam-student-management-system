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
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

public class AddAcademicRecordDialog extends JDialog {
    private JComboBox<Student> studentCombo;
    private JComboBox<String> termCombo;
    private JComboBox<Integer> yearCombo;
    private JComboBox<String> subjectCombo; // simplified: you need subjects table
    private JTextField caField, examField, gradeField;

    public AddAcademicRecordDialog(JFrame parent) {
        super(parent, "Add Academic Record", true);
        setSize(500, 400);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        // Student
        panel.add(new JLabel("Student:"));
        studentCombo = new JComboBox<>();
        loadStudents();
        panel.add(studentCombo);

        // Term
        panel.add(new JLabel("Term:"));
        termCombo = new JComboBox<>(new String[]{"Term 1", "Term 2", "Term 3"});
        panel.add(termCombo);

        // Year
        panel.add(new JLabel("Year:"));
        yearCombo = new JComboBox<>();
        for (int y = 2020; y <= 2030; y++) yearCombo.addItem(y);
        panel.add(yearCombo);

        // Subject (simplified – you can hardcode or load from a subjects table)
        panel.add(new JLabel("Subject:"));
        subjectCombo = new JComboBox<>(new String[]{"Mathematics", "English", "Science", "Social Studies"});
        panel.add(subjectCombo);

        // CA Score
        panel.add(new JLabel("CA Score:"));
        caField = new JTextField();
        panel.add(caField);

        // Exam Score
        panel.add(new JLabel("Exam Score:"));
        examField = new JTextField();
        panel.add(examField);

        // Grade
        panel.add(new JLabel("Grade (optional):"));
        gradeField = new JTextField();
        panel.add(gradeField);

        // Buttons
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        panel.add(saveBtn);
        panel.add(cancelBtn);

        add(panel);

        saveBtn.addActionListener(e -> saveRecord());
        cancelBtn.addActionListener(e -> dispose());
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

    private void saveRecord() {
        try {
            Student selected = (Student) studentCombo.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select a student.");
                return;
            }
            String term = (String) termCombo.getSelectedItem();
            int year = (int) yearCombo.getSelectedItem();
            String subjectName = (String) subjectCombo.getSelectedItem();
            double ca = Double.parseDouble(caField.getText());
            double exam = Double.parseDouble(examField.getText());
            String grade = gradeField.getText().trim();

            // In a real system you would map subjectName to subjectId
            // For simplicity, we'll use a dummy subjectId (1)
            int subjectId = 1; // You need to implement proper subject management

            AcademicRecord record = new AcademicRecord();
            record.setStudentId(selected.getId());
            record.setTerm(term);
            record.setYear(year);
            record.setSubjectId(subjectId);
            record.setCaScore(ca);
            record.setExamScore(exam);
            record.setGrade(grade.isEmpty() ? null : grade);

            AcademicRecordDAO dao = new AcademicRecordDAO();
            dao.addOrUpdateRecord(record);

            JOptionPane.showMessageDialog(this, "Record saved successfully!");
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid numeric score.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}  