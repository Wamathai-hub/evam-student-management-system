/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.evamstudentmanagement.gui;

import com.mycompany.evamstudentmanagement.dao.ClassDAO;
import com.mycompany.evamstudentmanagement.dao.StudentDAO;
import com.mycompany.evamstudentmanagement.model.ClassModel;
import com.mycompany.evamstudentmanagement.model.Student;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AddStudentDialog extends JDialog {
    private JTextField admissionField, firstNameField, lastNameField, dobField,
                       parentContactField, enrollmentField;
    private JComboBox<ClassModel> classCombo;
    private JRadioButton maleRadio, femaleRadio;
    private ButtonGroup genderGroup;

    public AddStudentDialog(JFrame parent) {
        super(parent, "Add Student", true);
        setSize(500, 400);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Admission No
        panel.add(new JLabel("Admission No:"));
        admissionField = new JTextField();
        panel.add(admissionField);

        // First Name
        panel.add(new JLabel("First Name:"));
        firstNameField = new JTextField();
        panel.add(firstNameField);

        // Last Name
        panel.add(new JLabel("Last Name:"));
        lastNameField = new JTextField();
        panel.add(lastNameField);

        // Date of Birth (yyyy-mm-dd)
        panel.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
        dobField = new JTextField();
        panel.add(dobField);

        // Gender
        panel.add(new JLabel("Gender:"));
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        maleRadio = new JRadioButton("Male");
        femaleRadio = new JRadioButton("Female");
        genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);
        genderPanel.add(maleRadio);
        genderPanel.add(femaleRadio);
        panel.add(genderPanel);

        // Class
        panel.add(new JLabel("Class:"));
        classCombo = new JComboBox<>();
        loadClasses();
        panel.add(classCombo);

        // Parent Contact
        panel.add(new JLabel("Parent Contact:"));
        parentContactField = new JTextField();
        panel.add(parentContactField);

        // Enrollment Date (yyyy-mm-dd)
        panel.add(new JLabel("Enrollment Date (YYYY-MM-DD):"));
        enrollmentField = new JTextField();
        panel.add(enrollmentField);

        // Buttons
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        panel.add(saveBtn);
        panel.add(cancelBtn);

        add(panel);

        saveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveStudent();
            }
        });

        cancelBtn.addActionListener(e -> dispose());
    }

    private void loadClasses() {
        try {
            ClassDAO classDAO = new ClassDAO();
            List<ClassModel> classes = classDAO.getAllClasses();
            for (ClassModel c : classes) {
                classCombo.addItem(c);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading classes: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveStudent() {
        try {
            String admission = admissionField.getText().trim();
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String dobStr = dobField.getText().trim();
            String contact = parentContactField.getText().trim();
            String enrollStr = enrollmentField.getText().trim();

            // Validate required fields
            if (admission.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
                dobStr.isEmpty() || contact.isEmpty() || enrollStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Parse Date of Birth
            LocalDate dob;
            try {
                dob = LocalDate.parse(dobStr);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Invalid date format for Date of Birth. Use YYYY-MM-DD",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Parse Enrollment Date
            LocalDate enrollDate;
            try {
                enrollDate = LocalDate.parse(enrollStr);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Invalid date format for Enrollment Date. Use YYYY-MM-DD",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Gender selection
            char gender;
            if (maleRadio.isSelected()) {
                gender = 'M';
            } else if (femaleRadio.isSelected()) {
                gender = 'F';
            } else {
                JOptionPane.showMessageDialog(this, "Please select gender",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Selected class
            ClassModel selectedClass = (ClassModel) classCombo.getSelectedItem();
            if (selectedClass == null) {
                JOptionPane.showMessageDialog(this, "Please select a class",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Create Student object
            Student student = new Student();
            student.setAdmissionNo(admission);
            student.setFirstName(firstName);
            student.setLastName(lastName);
            student.setDateOfBirth(dob);
            student.setGender(gender);
            student.setClassId(selectedClass.getId());
            student.setParentContact(contact);
            student.setEnrollmentDate(enrollDate);

            // Save to database
            StudentDAO studentDAO = new StudentDAO();
            studentDAO.addStudent(student);

            JOptionPane.showMessageDialog(this, "Student added successfully!");
            dispose();

        } catch (SQLException ex) {
            // Check for duplicate admission number error
            if (ex.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this, "Admission number already exists!",
                        "Duplicate Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}