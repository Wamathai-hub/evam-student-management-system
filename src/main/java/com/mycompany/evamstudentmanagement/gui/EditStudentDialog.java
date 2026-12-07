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
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class EditStudentDialog extends JDialog {
    private JTextField admissionField, firstNameField, lastNameField, dobField,
                       parentContactField, enrollmentField;
    private JComboBox<ClassModel> classCombo;
    private JRadioButton maleRadio, femaleRadio;
    private ButtonGroup genderGroup;
    private Student student;

    public EditStudentDialog(JFrame parent, Student student) {
        super(parent, "Edit Student", true);
        this.student = student;
        setSize(500, 400);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Admission No:"));
        admissionField = new JTextField();
        admissionField.setText(student.getAdmissionNo());
        panel.add(admissionField);

        panel.add(new JLabel("First Name:"));
        firstNameField = new JTextField();
        firstNameField.setText(student.getFirstName());
        panel.add(firstNameField);

        panel.add(new JLabel("Last Name:"));
        lastNameField = new JTextField();
        lastNameField.setText(student.getLastName());
        panel.add(lastNameField);

        panel.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
        dobField = new JTextField();
        dobField.setText(student.getDateOfBirth().toString());
        panel.add(dobField);

        panel.add(new JLabel("Gender:"));
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        maleRadio = new JRadioButton("Male");
        femaleRadio = new JRadioButton("Female");
        genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);
        if (student.getGender() == 'M') maleRadio.setSelected(true);
        else if (student.getGender() == 'F') femaleRadio.setSelected(true);
        genderPanel.add(maleRadio);
        genderPanel.add(femaleRadio);
        panel.add(genderPanel);

        panel.add(new JLabel("Class:"));
        classCombo = new JComboBox<>();
        loadClasses();
        // select the student's class
        for (int i = 0; i < classCombo.getItemCount(); i++) {
            ClassModel cm = classCombo.getItemAt(i);
            if (cm.getId() == student.getClassId()) {
                classCombo.setSelectedIndex(i);
                break;
            }
        }
        panel.add(classCombo);

        panel.add(new JLabel("Parent Contact:"));
        parentContactField = new JTextField();
        parentContactField.setText(student.getParentContact());
        panel.add(parentContactField);

        panel.add(new JLabel("Enrollment Date (YYYY-MM-DD):"));
        enrollmentField = new JTextField();
        enrollmentField.setText(student.getEnrollmentDate().toString());
        panel.add(enrollmentField);

        JButton saveBtn = new JButton("Update");
        JButton cancelBtn = new JButton("Cancel");
        panel.add(saveBtn);
        panel.add(cancelBtn);

        add(panel);

        saveBtn.addActionListener(e -> updateStudent());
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

    private void updateStudent() {
        try {
            String admission = admissionField.getText().trim();
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String dobStr = dobField.getText().trim();
            String contact = parentContactField.getText().trim();
            String enrollStr = enrollmentField.getText().trim();

            if (admission.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
                dobStr.isEmpty() || contact.isEmpty() || enrollStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate dob = LocalDate.parse(dobStr);
            LocalDate enrollDate = LocalDate.parse(enrollStr);

            char gender;
            if (maleRadio.isSelected()) gender = 'M';
            else if (femaleRadio.isSelected()) gender = 'F';
            else {
                JOptionPane.showMessageDialog(this, "Please select gender",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            ClassModel selectedClass = (ClassModel) classCombo.getSelectedItem();
            if (selectedClass == null) {
                JOptionPane.showMessageDialog(this, "Please select a class",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            student.setAdmissionNo(admission);
            student.setFirstName(firstName);
            student.setLastName(lastName);
            student.setDateOfBirth(dob);
            student.setGender(gender);
            student.setClassId(selectedClass.getId());
            student.setParentContact(contact);
            student.setEnrollmentDate(enrollDate);

            StudentDAO studentDAO = new StudentDAO();
            studentDAO.updateStudent(student);

            JOptionPane.showMessageDialog(this, "Student updated successfully!");
            dispose();

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}  
