/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.gui;

import com.mycompany.evamstudentmanagement.dao.ClassDAO;
import com.mycompany.evamstudentmanagement.dao.SubjectDAO;
import com.mycompany.evamstudentmanagement.model.ClassModel;
import com.mycompany.evamstudentmanagement.model.Subject;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ManageSubjectsDialog extends JDialog {
    private JTable table;
    private DefaultTableModel tableModel;
    private final SubjectDAO subjectDAO;
    private final ClassDAO classDAO;
    private final JTextField nameField;
    private final JComboBox<ClassModel> classCombo;
    private int editingId = -1;

    public ManageSubjectsDialog(JFrame parent) {
        super(parent, "Manage Subjects", true);
        subjectDAO = new SubjectDAO();
        classDAO = new ClassDAO();
        setSize(600, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inputPanel.add(new JLabel("Subject Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Class (optional):"));
        classCombo = new JComboBox<>();
        classCombo.addItem(null); // for no class
        loadClasses();
        inputPanel.add(classCombo);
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
        tableModel = new DefaultTableModel(new String[]{"ID", "Subject Name", "Class"}, 0);
        table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        loadSubjects();

        // Add listeners
        addBtn.addActionListener(e -> addSubject());
        updateBtn.addActionListener(e -> updateSubject());
        deleteBtn.addActionListener(e -> deleteSubject());
        clearBtn.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                editingId = (int) tableModel.getValueAt(row, 0);
                nameField.setText((String) tableModel.getValueAt(row, 1));
                String className = (String) tableModel.getValueAt(row, 2);
                // find class in combo
                for (int i = 0; i < classCombo.getItemCount(); i++) {
                    ClassModel cm = classCombo.getItemAt(i);
                    if (cm != null && cm.getClassName().equals(className)) {
                        classCombo.setSelectedIndex(i);
                        break;
                    } else if (className == null && cm == null) {
                        classCombo.setSelectedIndex(i);
                        break;
                    }
                }
            } else {
                editingId = -1;
            }
        });
    }

    private void loadClasses() {
        try {
            List<ClassModel> classes = classDAO.getAllClasses();
            for (ClassModel c : classes) {
                classCombo.addItem(c);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading classes: " + ex.getMessage());
        }
    }

    private void loadSubjects() {
        tableModel.setRowCount(0);
        try {
            List<Subject> subjects = subjectDAO.getAllSubjects();
            for (Subject s : subjects) {
                String className = "";
                if (s.getClassId() != null) {
                    ClassModel c = classDAO.getClassById(s.getClassId());
                    if (c != null) className = c.getClassName();
                }
                tableModel.addRow(new Object[]{s.getId(), s.getSubjectName(), className.isEmpty() ? null : className});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading subjects: " + ex.getMessage());
        }
    }

    private void addSubject() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Subject name cannot be empty.");
            return;
        }
        Subject subject = new Subject();
        subject.setSubjectName(name);
        ClassModel selected = (ClassModel) classCombo.getSelectedItem();
        subject.setClassId(selected == null ? null : selected.getId());
        try {
            subjectDAO.addSubject(subject);
            JOptionPane.showMessageDialog(this, "Subject added.");
            loadSubjects();
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateSubject() {
        if (editingId == -1) {
            JOptionPane.showMessageDialog(this, "Select a subject to update.");
            return;
        }
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Subject name cannot be empty.");
            return;
        }
        Subject subject = new Subject();
        subject.setId(editingId);
        subject.setSubjectName(name);
        ClassModel selected = (ClassModel) classCombo.getSelectedItem();
        subject.setClassId(selected == null ? null : selected.getId());
        try {
            subjectDAO.updateSubject(subject);
            JOptionPane.showMessageDialog(this, "Subject updated.");
            loadSubjects();
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteSubject() {
        if (editingId == -1) {
            JOptionPane.showMessageDialog(this, "Select a subject to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this subject?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                subjectDAO.deleteSubject(editingId);
                JOptionPane.showMessageDialog(this, "Subject deleted.");
                loadSubjects();
                clearForm();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void clearForm() {
        nameField.setText("");
        classCombo.setSelectedIndex(0);
        table.clearSelection();
        editingId = -1;
    }
}
