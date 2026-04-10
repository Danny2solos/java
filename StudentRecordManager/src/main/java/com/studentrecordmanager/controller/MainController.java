package com.studentrecordmanager.controller;

import com.studentrecordmanager.database.AcademicRecordDAO;
import com.studentrecordmanager.database.StudentDAO;
import com.studentrecordmanager.model.AcademicRecord;
import com.studentrecordmanager.model.Student;
import com.studentrecordmanager.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class MainController {

    @FXML private Label totalStudentsLabel;
    @FXML private Label passStudentsLabel;
    @FXML private Label failStudentsLabel;
    @FXML private Label averageOverviewLabel;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> classFilterCombo;
    @FXML private ComboBox<String> statusFilterCombo;

    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, Integer> studentIdColumn;
    @FXML private TableColumn<Student, String> fullNameColumn;
    @FXML private TableColumn<Student, String> classColumn;
    @FXML private TableColumn<Student, String> genderColumn;
    @FXML private TableColumn<Student, String> contactColumn;
    @FXML private TableColumn<Student, Double> averageColumn;
    @FXML private TableColumn<Student, String> statusColumn;

    @FXML private Label selectedNameLabel;
    @FXML private Label selectedGenderLabel;
    @FXML private Label selectedDobLabel;
    @FXML private Label selectedClassLabel;
    @FXML private Label selectedContactLabel;
    @FXML private Label selectedAddressLabel;
    @FXML private Label selectedAverageLabel;
    @FXML private Label selectedStatusLabel;

    @FXML private TableView<AcademicRecord> academicTable;
    @FXML private TableColumn<AcademicRecord, String> subjectColumn;
    @FXML private TableColumn<AcademicRecord, Integer> scoreColumn;

    @FXML private Button editStudentButton;
    @FXML private Button deleteStudentButton;
    @FXML private Button addRecordButton;
    @FXML private Button editRecordButton;
    @FXML private Button deleteRecordButton;

    private final StudentDAO studentDAO = new StudentDAO();
    private final AcademicRecordDAO academicRecordDAO = new AcademicRecordDAO();
    private final ObservableList<Student> students = FXCollections.observableArrayList();
    private final FilteredList<Student> filteredStudents = new FilteredList<>(students, student -> true);
    private final ObservableList<AcademicRecord> academicRecords = FXCollections.observableArrayList();
    private final DecimalFormat decimalFormat = new DecimalFormat("0.00");

    @FXML
    public void initialize() {
        setupTables();
        setupFilters();
        setupButtonState();
        loadStudents();
    }

    private void setupTables() {
        studentIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        classColumn.setCellValueFactory(new PropertyValueFactory<>("studentClass"));
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        contactColumn.setCellValueFactory(new PropertyValueFactory<>("contactNumber"));
        averageColumn.setCellValueFactory(new PropertyValueFactory<>("averageScore"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("performanceStatus"));
        studentTable.setItems(filteredStudents);

        subjectColumn.setCellValueFactory(new PropertyValueFactory<>("subject"));
        scoreColumn.setCellValueFactory(new PropertyValueFactory<>("score"));
        academicTable.setItems(academicRecords);

        studentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldStudent, newStudent) -> {
            updateStudentDetails(newStudent);
            loadAcademicRecords(newStudent);
        });
    }

    private void setupFilters() {
        classFilterCombo.setItems(FXCollections.observableArrayList("All Classes"));
        classFilterCombo.getSelectionModel().selectFirst();

        statusFilterCombo.setItems(FXCollections.observableArrayList("All Status", "Pass", "Fail", "No Record"));
        statusFilterCombo.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFilters());
        classFilterCombo.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters());
        statusFilterCombo.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters());
    }

    private void setupButtonState() {
        editStudentButton.disableProperty().bind(studentTable.getSelectionModel().selectedItemProperty().isNull());
        deleteStudentButton.disableProperty().bind(studentTable.getSelectionModel().selectedItemProperty().isNull());
        addRecordButton.disableProperty().bind(studentTable.getSelectionModel().selectedItemProperty().isNull());
        editRecordButton.disableProperty().bind(academicTable.getSelectionModel().selectedItemProperty().isNull());
        deleteRecordButton.disableProperty().bind(academicTable.getSelectionModel().selectedItemProperty().isNull());
    }

    @FXML
    private void refreshData() {
        loadStudents();
    }

    @FXML
    private void openAddStudentDialog() {
        openStudentForm(null);
    }

    @FXML
    private void openEditStudentDialog() {
        Student selectedStudent = studentTable.getSelectionModel().getSelectedItem();
        if (selectedStudent == null) {
            AlertUtil.showWarning(getWindow(), "No Student Selected", "Please select a student first.");
            return;
        }
        openStudentForm(selectedStudent);
    }

    @FXML
    private void deleteSelectedStudent() {
        Student selectedStudent = studentTable.getSelectionModel().getSelectedItem();
        if (selectedStudent == null) {
            AlertUtil.showWarning(getWindow(), "No Student Selected", "Please select a student to delete.");
            return;
        }

        boolean confirmed = AlertUtil.showConfirmation(
                getWindow(),
                "Delete Student",
                "Delete " + selectedStudent.getFullName() + " and all linked academic records?"
        );

        if (!confirmed) {
            return;
        }

        try {
            studentDAO.delete(selectedStudent.getId());
            AlertUtil.showInfo(getWindow(), "Student Deleted", "Student deleted successfully.");
            loadStudents();
            clearStudentDetails();
        } catch (SQLException exception) {
            AlertUtil.showError(getWindow(), "Delete Failed", exception.getMessage());
        }
    }

    @FXML
    private void openAddAcademicDialog() {
        Student selectedStudent = studentTable.getSelectionModel().getSelectedItem();
        if (selectedStudent == null) {
            AlertUtil.showWarning(getWindow(), "No Student Selected", "Please select a student first.");
            return;
        }
        openAcademicRecordForm(selectedStudent, null);
    }

    @FXML
    private void openEditAcademicDialog() {
        Student selectedStudent = studentTable.getSelectionModel().getSelectedItem();
        AcademicRecord selectedRecord = academicTable.getSelectionModel().getSelectedItem();

        if (selectedStudent == null || selectedRecord == null) {
            AlertUtil.showWarning(getWindow(), "No Record Selected", "Please select an academic record first.");
            return;
        }

        openAcademicRecordForm(selectedStudent, selectedRecord);
    }

    @FXML
    private void deleteSelectedAcademicRecord() {
        AcademicRecord selectedRecord = academicTable.getSelectionModel().getSelectedItem();
        Student selectedStudent = studentTable.getSelectionModel().getSelectedItem();

        if (selectedStudent == null || selectedRecord == null) {
            AlertUtil.showWarning(getWindow(), "No Record Selected", "Please select a record to delete.");
            return;
        }

        boolean confirmed = AlertUtil.showConfirmation(
                getWindow(),
                "Delete Academic Record",
                "Delete " + selectedRecord.getSubject() + " for " + selectedStudent.getFullName() + "?"
        );

        if (!confirmed) {
            return;
        }

        try {
            academicRecordDAO.delete(selectedRecord.getId());
            AlertUtil.showInfo(getWindow(), "Record Deleted", "Academic record deleted successfully.");
            loadStudentsAndKeepSelection(selectedStudent.getId());
        } catch (SQLException exception) {
            AlertUtil.showError(getWindow(), "Delete Failed", exception.getMessage());
        }
    }

    private void openStudentForm(Student student) {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(
                    getClass().getResource("/fxml/StudentForm.fxml")));
            Parent root = loader.load();

            StudentFormController controller = loader.getController();
            Stage dialogStage = new Stage();
            dialogStage.initOwner(getWindow());
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setTitle(student == null ? "Add Student" : "Edit Student");
            dialogStage.setScene(new Scene(root));
            dialogStage.getScene().getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource("/css/app.css")).toExternalForm());

            controller.setStage(dialogStage);
            controller.setStudent(student);
            controller.setOnSaved(() -> {
                if (student == null) {
                    loadStudents();
                } else {
                    loadStudentsAndKeepSelection(student.getId());
                }
            });

            dialogStage.showAndWait();
        } catch (IOException exception) {
            AlertUtil.showError(getWindow(), "Window Error", "Unable to open the student form.");
        }
    }

    private void openAcademicRecordForm(Student student, AcademicRecord record) {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(
                    getClass().getResource("/fxml/AcademicRecordForm.fxml")));
            Parent root = loader.load();

            AcademicRecordFormController controller = loader.getController();
            Stage dialogStage = new Stage();
            dialogStage.initOwner(getWindow());
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setTitle(record == null ? "Add Academic Record" : "Edit Academic Record");
            dialogStage.setScene(new Scene(root));
            dialogStage.getScene().getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource("/css/app.css")).toExternalForm());

            controller.setStage(dialogStage);
            controller.setStudent(student);
            controller.setAcademicRecord(record);
            controller.setOnSaved(() -> loadStudentsAndKeepSelection(student.getId()));

            dialogStage.showAndWait();
        } catch (IOException exception) {
            AlertUtil.showError(getWindow(), "Window Error", "Unable to open the academic record form.");
        }
    }

    private void loadStudents() {
        try {
            students.setAll(studentDAO.findAllWithStats());
            populateClassFilter();
            applyFilters();
            updateDashboardStats();
            if (studentTable.getSelectionModel().getSelectedItem() == null) {
                if (!studentTable.getItems().isEmpty()) {
                    studentTable.getSelectionModel().selectFirst();
                } else {
                    clearStudentDetails();
                }
            }
        } catch (SQLException exception) {
            AlertUtil.showError(getWindow(), "Database Error", exception.getMessage());
        }
    }

    private void loadStudentsAndKeepSelection(int selectedStudentId) {
        loadStudents();
        if (selectedStudentId > 0) {
            for (Student student : studentTable.getItems()) {
                if (student.getId() == selectedStudentId) {
                    studentTable.getSelectionModel().select(student);
                    studentTable.scrollTo(student);
                    return;
                }
            }
        }

        if (!studentTable.getItems().isEmpty()) {
            studentTable.getSelectionModel().selectFirst();
        } else {
            clearStudentDetails();
        }
    }

    private void loadAcademicRecords(Student student) {
        academicRecords.clear();
        if (student == null) {
            return;
        }

        try {
            List<AcademicRecord> records = academicRecordDAO.findByStudentId(student.getId());
            academicRecords.setAll(records);
            updateSelectedPerformance(records);
        } catch (SQLException exception) {
            AlertUtil.showError(getWindow(), "Database Error", exception.getMessage());
        }
    }

    private void applyFilters() {
        String searchText = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String selectedClass = classFilterCombo.getValue();
        String selectedStatus = statusFilterCombo.getValue();

        filteredStudents.setPredicate(student -> {
            boolean matchesSearch = searchText.isBlank()
                    || student.getFullName().toLowerCase().contains(searchText)
                    || (student.getStudentClass() != null && student.getStudentClass().toLowerCase().contains(searchText));

            boolean matchesClass = selectedClass == null
                    || selectedClass.equals("All Classes")
                    || (student.getStudentClass() != null && selectedClass.equalsIgnoreCase(student.getStudentClass()));

            boolean matchesStatus = selectedStatus == null
                    || selectedStatus.equals("All Status")
                    || (student.getPerformanceStatus() != null && selectedStatus.equalsIgnoreCase(student.getPerformanceStatus()));

            return matchesSearch && matchesClass && matchesStatus;
        });

        updateDashboardStats();
    }

    private void populateClassFilter() {
        Set<String> classSet = students.stream()
                .map(Student::getStudentClass)
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.toCollection(TreeSet::new));

        ObservableList<String> items = FXCollections.observableArrayList();
        items.add("All Classes");
        items.addAll(classSet);

        String currentSelection = classFilterCombo.getValue();
        classFilterCombo.setItems(items);
        if (currentSelection != null && items.contains(currentSelection)) {
            classFilterCombo.setValue(currentSelection);
        } else {
            classFilterCombo.getSelectionModel().selectFirst();
        }
    }

    private void updateStudentDetails(Student student) {
        if (student == null) {
            clearStudentDetails();
            return;
        }

        selectedNameLabel.setText(blankIfNull(student.getFullName()));
        selectedGenderLabel.setText(blankIfNull(student.getGender()));
        selectedDobLabel.setText(student.getDateOfBirth() == null ? "—" : student.getDateOfBirth().toString());
        selectedClassLabel.setText(blankIfNull(student.getStudentClass()));
        selectedContactLabel.setText(blankIfNull(student.getContactNumber()));
        selectedAddressLabel.setText(student.getAddress() == null || student.getAddress().isBlank() ? "—" : student.getAddress());
        selectedAverageLabel.setText("No Record".equals(student.getPerformanceStatus()) ? "No record" : decimalFormat.format(student.getAverageScore()));
        selectedStatusLabel.setText(blankIfNull(student.getPerformanceStatus()));
    }

    private void updateSelectedPerformance(List<AcademicRecord> records) {
        if (records == null || records.isEmpty()) {
            selectedAverageLabel.setText("No record");
            selectedStatusLabel.setText("No Record");
            return;
        }

        double average = records.stream().mapToInt(AcademicRecord::getScore).average().orElse(0);
        selectedAverageLabel.setText(decimalFormat.format(average));
        selectedStatusLabel.setText(average >= 50 ? "Pass" : "Fail");
    }

    private void clearStudentDetails() {
        selectedNameLabel.setText("—");
        selectedGenderLabel.setText("—");
        selectedDobLabel.setText("—");
        selectedClassLabel.setText("—");
        selectedContactLabel.setText("—");
        selectedAddressLabel.setText("—");
        selectedAverageLabel.setText("—");
        selectedStatusLabel.setText("—");
        academicRecords.clear();
    }

    private void updateDashboardStats() {
        totalStudentsLabel.setText(String.valueOf(filteredStudents.size()));

        long passCount = filteredStudents.stream().filter(student -> "Pass".equalsIgnoreCase(student.getPerformanceStatus())).count();
        long failCount = filteredStudents.stream().filter(student -> "Fail".equalsIgnoreCase(student.getPerformanceStatus())).count();
        double schoolAverage = filteredStudents.stream()
                .filter(student -> !"No Record".equalsIgnoreCase(student.getPerformanceStatus()))
                .mapToDouble(Student::getAverageScore)
                .average()
                .orElse(0);

        passStudentsLabel.setText(String.valueOf(passCount));
        failStudentsLabel.setText(String.valueOf(failCount));
        averageOverviewLabel.setText("School Average: " + decimalFormat.format(schoolAverage));
    }

    private Window getWindow() {
        if (studentTable == null || studentTable.getScene() == null) {
            return null;
        }
        return studentTable.getScene().getWindow();
    }

    private String blankIfNull(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }
}
