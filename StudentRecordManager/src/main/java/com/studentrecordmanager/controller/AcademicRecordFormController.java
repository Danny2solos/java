package com.studentrecordmanager.controller;

import com.studentrecordmanager.database.AcademicRecordDAO;
import com.studentrecordmanager.model.AcademicRecord;
import com.studentrecordmanager.model.Student;
import com.studentrecordmanager.util.AlertUtil;
import com.studentrecordmanager.util.ValidationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class AcademicRecordFormController {

    @FXML private Label studentNameLabel;
    @FXML private TextField subjectField;
    @FXML private TextField scoreField;

    private final AcademicRecordDAO academicRecordDAO = new AcademicRecordDAO();
    private Stage stage;
    private Student student;
    private AcademicRecord academicRecord;
    private Runnable onSaved;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setStudent(Student student) {
        this.student = student;
        if (student != null) {
            studentNameLabel.setText(student.getFullName());
        }
    }

    public void setAcademicRecord(AcademicRecord academicRecord) {
        this.academicRecord = academicRecord;
        if (academicRecord != null) {
            subjectField.setText(academicRecord.getSubject());
            scoreField.setText(String.valueOf(academicRecord.getScore()));
        }
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML
    private void saveAcademicRecord() {
        String validationMessage = ValidationUtil.validateAcademicRecord(subjectField.getText(), scoreField.getText());
        if (validationMessage != null) {
            AlertUtil.showWarning(stage, "Validation Error", validationMessage);
            return;
        }

        AcademicRecord record = academicRecord == null ? new AcademicRecord() : academicRecord;
        record.setStudentId(student.getId());
        record.setSubject(subjectField.getText().trim());
        record.setScore(Integer.parseInt(scoreField.getText().trim()));

        try {
            if (academicRecord == null) {
                academicRecordDAO.insert(record);
                AlertUtil.showInfo(stage, "Record Added", "Academic record saved successfully.");
            } else {
                academicRecordDAO.update(record);
                AlertUtil.showInfo(stage, "Record Updated", "Academic record updated successfully.");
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
