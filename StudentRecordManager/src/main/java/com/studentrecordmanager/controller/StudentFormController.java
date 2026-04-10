package com.studentrecordmanager.controller;

import com.studentrecordmanager.database.StudentDAO;
import com.studentrecordmanager.model.Student;
import com.studentrecordmanager.util.AlertUtil;
import com.studentrecordmanager.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class StudentFormController {

    @FXML private TextField fullNameField;
    @FXML private ComboBox<String> genderCombo;
    @FXML private DatePicker dateOfBirthPicker;
    @FXML private TextField classField;
    @FXML private TextField contactField;
    @FXML private TextArea addressArea;

    private final StudentDAO studentDAO = new StudentDAO();
    private Stage stage;
    private Student student;
    private Runnable onSaved;

    @FXML
    public void initialize() {
        genderCombo.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setStudent(Student student) {
        this.student = student;

        if (student != null) {
            fullNameField.setText(student.getFullName());
            genderCombo.setValue(student.getGender());
            dateOfBirthPicker.setValue(student.getDateOfBirth());
            classField.setText(student.getStudentClass());
            contactField.setText(student.getContactNumber());
            addressArea.setText(student.getAddress());
        }
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML
    private void saveStudent() {
        Student formStudent = student == null ? new Student() : student;
        formStudent.setFullName(fullNameField.getText() == null ? null : fullNameField.getText().trim());
        formStudent.setGender(genderCombo.getValue());
        formStudent.setDateOfBirth(dateOfBirthPicker.getValue());
        formStudent.setStudentClass(classField.getText() == null ? null : classField.getText().trim());
        formStudent.setContactNumber(contactField.getText() == null ? null : contactField.getText().trim());
        formStudent.setAddress(addressArea.getText() == null ? null : addressArea.getText().trim());

        String validationMessage = ValidationUtil.validateStudent(formStudent);
        if (validationMessage != null) {
            AlertUtil.showWarning(stage, "Validation Error", validationMessage);
            return;
        }

        try {
            if (student == null) {
                int generatedId = studentDAO.insert(formStudent);
                formStudent.setId(generatedId);
                AlertUtil.showInfo(stage, "Student Added", "Student saved successfully.");
            } else {
                studentDAO.update(formStudent);
                AlertUtil.showInfo(stage, "Student Updated", "Student updated successfully.");
            }

            if (onSaved != null) {
                onSaved.run();
            }

            closeWindow();
        } catch (SQLException exception) {
            AlertUtil.showError(stage, "Save Failed", exception.getMessage());
        }
    }

    @FXML
    private void closeWindow() {
        if (stage != null) {
            stage.close();
        }
    }
}
