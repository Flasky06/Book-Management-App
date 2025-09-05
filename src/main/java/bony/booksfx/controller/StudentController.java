package bony.booksfx.controller;

import bony.booksfx.dto.Gender;
import bony.booksfx.dto.StudentDto;
import bony.booksfx.service.StudentService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class StudentController {

    @FXML
    private TableView<StudentDto> studentTable;

    @FXML
    private TableColumn<StudentDto, String> firstNameCol;

    @FXML
    private TableColumn<StudentDto, String> lastNameCol;

    @FXML
    private TableColumn<StudentDto, Integer> idNoCol;

    @FXML
    private TableColumn<StudentDto, String> phoneNoCol;

    @FXML
    private TableColumn<StudentDto, Gender> genderCol;

    @FXML
    private Label statusLabel;

    private final StudentService studentService = new StudentService();

    @FXML
    public void initialize() {
        // Set up table columns with proper generic types
        firstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        idNoCol.setCellValueFactory(new PropertyValueFactory<>("idNo"));
        phoneNoCol.setCellValueFactory(new PropertyValueFactory<>("phoneNo"));
        genderCol.setCellValueFactory(new PropertyValueFactory<>("gender"));

        // Load data from backend
        loadStudents();
    }

    private void loadStudents() {
        try {
            if (statusLabel != null) {
                statusLabel.setText("Loading students...");
            }
            List<StudentDto> students = studentService.getAllStudents();
            ObservableList<StudentDto> observableList = FXCollections.observableArrayList(students);
            studentTable.setItems(observableList);
            if (statusLabel != null) {
                statusLabel.setText("Loaded " + students.size() + " students");
            }
        } catch (Exception e) {
            System.err.println("Error loading students: " + e.getMessage());
            e.printStackTrace();
            if (statusLabel != null) {
                statusLabel.setText("Error loading students: " + e.getMessage());
            }
        }
    }

    // Method to refresh data
    @FXML
    private void refreshStudents() {
        loadStudents();
    }

    @FXML
    private void addNewStudent() {
        try {
            // Load the add student view
            FXMLLoader loader = new FXMLLoader(getClass()
                    .getResource("/bony/booksfx/add-student-view.fxml"));
            Parent root = loader.load();

            // Get current stage
            Stage stage = (Stage) studentTable.getScene().getWindow();

            // Set new scene
            stage.setScene(new Scene(root));
            stage.setTitle("Add New Student");

        } catch (IOException e) {
            System.err.println("Error loading add student view: " + e.getMessage());
            e.printStackTrace();
            if (statusLabel != null) {
                statusLabel.setText("Error opening add student form");
            }
        }
    }
}