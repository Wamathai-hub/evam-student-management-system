/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.gui;

import com.mycompany.evamstudentmanagement.dao.StudentDAO;
import com.mycompany.evamstudentmanagement.model.Student;
import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class StudentListReport extends JDialog {
    private JTextArea reportArea;

    public StudentListReport(JFrame parent) {
        super(parent, "Student List Report", true);
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        add(new JScrollPane(reportArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton exportBtn = new JButton("Export to CSV");
        exportBtn.addActionListener(e -> exportToCSV());
        buttonPanel.add(exportBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        generateReport();
    }

    private void generateReport() {
        try {
            StudentDAO dao = new StudentDAO();
            List<Student> students = dao.getAllStudents();
            StringBuilder sb = new StringBuilder();
            sb.append("Student List Report\n");
            sb.append("===================\n\n");
            for (Student s : students) {
                sb.append("Admission: ").append(s.getAdmissionNo())
                  .append(", Name: ").append(s.getFirstName()).append(" ").append(s.getLastName())
                  .append(", Class ID: ").append(s.getClassId())
                  .append(", Parent: ").append(s.getParentContact()).append("\n");
            }
            reportArea.setText(sb.toString());
        } catch (SQLException ex) {
            reportArea.setText("Error loading students: " + ex.getMessage());
        }
    }

    private void exportToCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("student_list.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
                fw.write("Admission No,First Name,Last Name,Class ID,Parent Contact\n");
                StudentDAO dao = new StudentDAO();
                List<Student> students = dao.getAllStudents();
                for (Student s : students) {
                    fw.write(String.format("%s,%s,%s,%d,%s\n",
                            s.getAdmissionNo(),
                            s.getFirstName(),
                            s.getLastName(),
                            s.getClassId(),
                            s.getParentContact()));
                }
                JOptionPane.showMessageDialog(this, "Report exported successfully!");
            } catch (IOException | SQLException ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
            }
        }
    }
}   