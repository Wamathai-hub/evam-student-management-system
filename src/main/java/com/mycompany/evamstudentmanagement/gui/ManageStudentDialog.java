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
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ManageStudentDialog extends JDialog {
    private JTable table;
    private DefaultTableModel tableModel;
    private final StudentDAO studentDAO;
    private final ClassDAO classDAO;
    private final JTextField admissionField, firstNameField, lastNameField, dobField,
                         parentContactField, enrollmentField;
    private final JComboBox<ClassModel> classCombo;
    private final JRadioButton maleRadio, femaleRadio;
    private final ButtonGroup genderGroup;
    private int editingId = -1;

    public ManageStudentDialog(JFrame parent) {
        super(parent, "Manage Students", true);
        studentDAO = new StudentDAO();
        classDAO = new ClassDAO();
        setSize(900, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // ---- Input panel (top) ----
        JPanel inputPanel = new JPanel(new GridLayout(9, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inputPanel.add(new JLabel("Admission No:"));
        admissionField = new JTextField();
        inputPanel.add(admissionField);

        inputPanel.add(new JLabel("First Name:"));
        firstNameField = new JTextField();
        inputPanel.add(firstNameField);

        inputPanel.add(new JLabel("Last Name:"));
        lastNameField = new JTextField();
        inputPanel.add(lastNameField);

        inputPanel.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
        dobField = new JTextField();
        inputPanel.add(dobField);

        inputPanel.add(new JLabel("Gender:"));
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        maleRadio = new JRadioButton("Male");
        femaleRadio = new JRadioButton("Female");
        genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);
        genderPanel.add(maleRadio);
        genderPanel.add(femaleRadio);
        inputPanel.add(genderPanel);

        inputPanel.add(new JLabel("Class:"));
        classCombo = new JComboBox<>();
        loadClasses();
        inputPanel.add(classCombo);

        inputPanel.add(new JLabel("Parent Contact:"));
        parentContactField = new JTextField();
        inputPanel.add(parentContactField);

        inputPanel.add(new JLabel("Enrollment Date (YYYY-MM-DD):"));
        enrollmentField = new JTextField();
        inputPanel.add(enrollmentField);

        add(inputPanel, BorderLayout.NORTH);

        // ---- Button panel (south) ----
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

        // ---- Table (center) ----
        tableModel = new DefaultTableModel(new String[]{
            "ID", "Admission No", "First Name", "Last Name", "Class", "Parent Contact"
        }, 0);
        table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        loadStudents();

        // ---- Event listeners ----
        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                editingId = (int) tableModel.getValueAt(row, 0);
                admissionField.setText((String) tableModel.getValueAt(row, 1));
                firstNameField.setText((String) tableModel.getValueAt(row, 2));
                lastNameField.setText((String) tableModel.getValueAt(row, 3));
                parentContactField.setText((String) tableModel.getValueAt(row, 5));

                // Fetch full student details to fill DOB, enrollment, gender, class
                try {
                    List<Student> students = studentDAO.getAllStudents();
                    Student s = students.stream().filter(st -> st.getId() == editingId).findFirst().orElse(null);
                    if (s != null) {
                        dobField.setText(s.getDateOfBirth().toString());
                        enrollmentField.setText(s.getEnrollmentDate().toString());
                        if (s.getGender() == 'M') maleRadio.setSelected(true);
                        else femaleRadio.setSelected(true);
                        // Select the class in combo
                        for (int i = 0; i < classCombo.getItemCount(); i++) {
                            ClassModel cm = classCombo.getItemAt(i);
                            if (cm != null && cm.getId() == s.getClassId()) {
                                classCombo.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error loading student details: " + ex.getMessage());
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

    private void loadStudents() {
        tableModel.setRowCount(0);
        try {
            List<Student> students = studentDAO.getAllStudents();
            for (Student s : students) {
                String className = "";
                try {
                    ClassModel c = classDAO.getClassById(s.getClassId());
                    if (c != null) className = c.getClassName();
                } catch (SQLException e) {
                    className = "N/A";
                }
                tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getAdmissionNo(),
                    s.getFirstName(),
                    s.getLastName(),
                    className,
                    s.getParentContact()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
        }
    }

    private void addStudent() {
        try {
            String admission = admissionField.getText().trim();
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String dobStr = dobField.getText().trim();
            String contact = parentContactField.getText().trim();
            String enrollStr = enrollmentField.getText().trim();

            if (admission.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
                dobStr.isEmpty() || contact.isEmpty() || enrollStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }

            LocalDate dob = LocalDate.parse(dobStr);
            LocalDate enrollDate = LocalDate.parse(enrollStr);
            char gender = maleRadio.isSelected() ? 'M' : (femaleRadio.isSelected() ? 'F' : 0);
            if (gender == 0) {
                JOptionPane.showMessageDialog(this, "Please select gender");
                return;
            }
            ClassModel selectedClass = (ClassModel) classCombo.getSelectedItem();
            if (selectedClass == null) {
                JOptionPane.showMessageDialog(this, "Please select a class");
                return;
            }

            Student student = new Student();
            student.setAdmissionNo(admission);
            student.setFirstName(firstName);
            student.setLastName(lastName);
            student.setDateOfBirth(dob);
            student.setGender(gender);
            student.setClassId(selectedClass.getId());
            student.setParentContact(contact);
            student.setEnrollmentDate(enrollDate);

            studentDAO.addStudent(student);
            JOptionPane.showMessageDialog(this, "Student added successfully.");
            loadStudents();
            clearForm();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding student: " + ex.getMessage());
        }
    }

    private void updateStudent() {
        if (editingId == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to update.");
            return;
        }
        try {
            String admission = admissionField.getText().trim();
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String dobStr = dobField.getText().trim();
            String contact = parentContactField.getText().trim();
            String enrollStr = enrollmentField.getText().trim();

            if (admission.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
                dobStr.isEmpty() || contact.isEmpty() || enrollStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }

            LocalDate dob = LocalDate.parse(dobStr);
            LocalDate enrollDate = LocalDate.parse(enrollStr);
            char gender = maleRadio.isSelected() ? 'M' : (femaleRadio.isSelected() ? 'F' : 0);
            if (gender == 0) {
                JOptionPane.showMessageDialog(this, "Please select gender");
                return;
            }
            ClassModel selectedClass = (ClassModel) classCombo.getSelectedItem();
            if (selectedClass == null) {
                JOptionPane.showMessageDialog(this, "Please select a class");
                return;
            }

            Student student = new Student();
            student.setId(editingId);
            student.setAdmissionNo(admission);
            student.setFirstName(firstName);
            student.setLastName(lastName);
            student.setDateOfBirth(dob);
            student.setGender(gender);
            student.setClassId(selectedClass.getId());
            student.setParentContact(contact);
            student.setEnrollmentDate(enrollDate);

            studentDAO.updateStudent(student);
            JOptionPane.showMessageDialog(this, "Student updated successfully.");
            loadStudents();
            clearForm();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating student: " + ex.getMessage());
        }
    }

    private void deleteStudent() {
        if (editingId == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this student?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                studentDAO.deleteStudent(editingId);
                JOptionPane.showMessageDialog(this, "Student deleted successfully.");
                loadStudents();
                clearForm();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage());
            }
        }
    }

    private void clearForm() {
        admissionField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        dobField.setText("");
        parentContactField.setText("");
        enrollmentField.setText("");
        genderGroup.clearSelection();
        classCombo.setSelectedIndex(0);
        table.clearSelection();
        editingId = -1;
    }
}