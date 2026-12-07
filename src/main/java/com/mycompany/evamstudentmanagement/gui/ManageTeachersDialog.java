/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.gui;

import com.mycompany.evamstudentmanagement.dao.TeacherDAO;
import com.mycompany.evamstudentmanagement.model.Teacher;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

public class ManageTeachersDialog extends JDialog {
    private JTable table;
    private DefaultTableModel tableModel;
    private TeacherDAO teacherDAO;
    private JTextField codeField, firstNameField, lastNameField, subjectField,
                       emailField, phoneField, qualificationField;
    private int editingId = -1;

    public ManageTeachersDialog(JFrame parent) {
        super(parent, "Manage Teachers", true);
        teacherDAO = new TeacherDAO();
        setSize(700, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inputPanel.add(new JLabel("Teacher Code:"));
        codeField = new JTextField();
        inputPanel.add(codeField);
        inputPanel.add(new JLabel("First Name:"));
        firstNameField = new JTextField();
        inputPanel.add(firstNameField);
        inputPanel.add(new JLabel("Last Name:"));
        lastNameField = new JTextField();
        inputPanel.add(lastNameField);
        inputPanel.add(new JLabel("Subject:"));
        subjectField = new JTextField();
        inputPanel.add(subjectField);
        inputPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        inputPanel.add(emailField);
        inputPanel.add(new JLabel("Phone:"));
        phoneField = new JTextField();
        inputPanel.add(phoneField);
        inputPanel.add(new JLabel("Qualification:"));
        qualificationField = new JTextField();
        inputPanel.add(qualificationField);

        add(inputPanel, BorderLayout.NORTH);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Code", "First Name", "Last Name", "Subject", "Email", "Phone"}, 0);
        table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        loadTeachers();

        // Listeners
        addBtn.addActionListener(e -> addTeacher());
        updateBtn.addActionListener(e -> updateTeacher());
        deleteBtn.addActionListener(e -> deleteTeacher());
        clearBtn.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                editingId = (int) tableModel.getValueAt(row, 0);
                codeField.setText((String) tableModel.getValueAt(row, 1));
                firstNameField.setText((String) tableModel.getValueAt(row, 2));
                lastNameField.setText((String) tableModel.getValueAt(row, 3));
                subjectField.setText((String) tableModel.getValueAt(row, 4));
                emailField.setText((String) tableModel.getValueAt(row, 5));
                phoneField.setText((String) tableModel.getValueAt(row, 6));
                // qualification is not in the table, but you could add it if needed
            } else {
                editingId = -1;
            }
        });
    }

    private void loadTeachers() {
        tableModel.setRowCount(0);
        try {
            List<Teacher> teachers = teacherDAO.getAllTeachers();
            for (Teacher t : teachers) {
                tableModel.addRow(new Object[]{
                        t.getId(),
                        t.getTeacherCode(),
                        t.getFirstName(),
                        t.getLastName(),
                        t.getSubject(),
                        t.getEmail(),
                        t.getPhone()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading teachers: " + ex.getMessage());
        }
    }

    private void addTeacher() {
        if (validateFields()) {
            Teacher teacher = new Teacher();
            teacher.setTeacherCode(codeField.getText().trim());
            teacher.setFirstName(firstNameField.getText().trim());
            teacher.setLastName(lastNameField.getText().trim());
            teacher.setSubject(subjectField.getText().trim());
            teacher.setEmail(emailField.getText().trim());
            teacher.setPhone(phoneField.getText().trim());
            teacher.setQualification(qualificationField.getText().trim());
            try {
                teacherDAO.addTeacher(teacher);
                JOptionPane.showMessageDialog(this, "Teacher added successfully.");
                loadTeachers();
                clearForm();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error adding teacher: " + ex.getMessage());
            }
        }
    }

    private void updateTeacher() {
        if (editingId == -1) {
            JOptionPane.showMessageDialog(this, "Select a teacher to update.");
            return;
        }
        if (validateFields()) {
            Teacher teacher = new Teacher();
            teacher.setId(editingId);
            teacher.setTeacherCode(codeField.getText().trim());
            teacher.setFirstName(firstNameField.getText().trim());
            teacher.setLastName(lastNameField.getText().trim());
            teacher.setSubject(subjectField.getText().trim());
            teacher.setEmail(emailField.getText().trim());
            teacher.setPhone(phoneField.getText().trim());
            teacher.setQualification(qualificationField.getText().trim());
            try {
                teacherDAO.updateTeacher(teacher);
                JOptionPane.showMessageDialog(this, "Teacher updated successfully.");
                loadTeachers();
                clearForm();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error updating teacher: " + ex.getMessage());
            }
        }
    }

    private void deleteTeacher() {
        if (editingId == -1) {
            JOptionPane.showMessageDialog(this, "Select a teacher to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this teacher?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                teacherDAO.deleteTeacher(editingId);
                JOptionPane.showMessageDialog(this, "Teacher deleted successfully.");
                loadTeachers();
                clearForm();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting teacher: " + ex.getMessage());
            }
        }
    }

    private boolean validateFields() {
        if (codeField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Teacher Code is required.");
            return false;
        }
        if (firstNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "First Name is required.");
            return false;
        }
        if (lastNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Last Name is required.");
            return false;
        }
        // Email and phone could be optional, but we'll allow empty.
        return true;
    }

    private void clearForm() {
        codeField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        subjectField.setText("");
        emailField.setText("");
        phoneField.setText("");
        qualificationField.setText("");
        table.clearSelection();
        editingId = -1;
    }
}
