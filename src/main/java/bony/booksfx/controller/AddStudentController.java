package bony.booksfx.controller;

import bony.booksfx.dto.Gender;
import bony.booksfx.dto.StudentDto;
import bony.booksfx.service.StudentService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class AddStudentController {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField idNoField;

    @FXML
    private TextField phoneNoField;

    @FXML
    private ComboBox<Gender> genderComboBox;

    @FXML
    private Label messageLabel;

    private final StudentService studentService = new StudentService();

    @FXML
    public void initialize() {
        // Initialize gender combo box
        genderComboBox.setItems(FXCollections.observableArrayList(Gender.values()));
        genderComboBox.getSelectionModel().selectFirst(); // Select first item by default

        // Clear any initial message
        messageLabel.setText("");
    }

    @FXML
    private void saveStudent() {
        try {
            // Clear previous messages
            messageLabel.setText("");
            messageLabel.setStyle("-fx-text-fill: red;");

            // Validate input
            if (!validateInput()) {
                return;
            }

            // Create new student DTO
            StudentDto newStudent = new StudentDto();
            newStudent.setFirstName(firstNameField.getText().trim());
            newStudent.setLastName(lastNameField.getText().trim());
            newStudent.setIdNo(Integer.parseInt(idNoField.getText().trim()));
            newStudent.setPhoneNo(phoneNoField.getText().trim());
            newStudent.setGender(genderComboBox.getValue());

            // Save student via service
            StudentDto savedStudent = studentService.createStudent(newStudent);

            // Show success message
            messageLabel.setText("Student saved successfully!");
            messageLabel.setStyle("-fx-text-fill: green;");

            // Clear form after successful save
            clearForm();

        } catch (NumberFormatException e) {
            messageLabel.setText("Please enter a valid ID number (numbers only).");
        } catch (Exception e) {
            messageLabel.setText("Error saving student: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void clearForm() {
        firstNameField.clear();
        lastNameField.clear();
        idNoField.clear();
        phoneNoField.clear();
        genderComboBox.getSelectionModel().selectFirst();
        messageLabel.setText("");
    }

    @FXML
    private void goBack() {
        try {
            // Load the student management view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/bony/booksfx/student-view.fxml"));
            Parent root = loader.load();

            // Get current stage
            Stage stage = (Stage) firstNameField.getScene().getWindow();

            // Set new scene
            stage.setScene(new Scene(root));
            stage.setTitle("Student Management");

        } catch (IOException e) {
            System.err.println("Error loading student view: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean validateInput() {
        StringBuilder errorMessage = new StringBuilder();

        // Check first name
        if (firstNameField.getText().trim().isEmpty()) {
            errorMessage.append("First name is required.\n");
        }

        // Check last name
        if (lastNameField.getText().trim().isEmpty()) {
            errorMessage.append("Last name is required.\n");
        }

        // Check ID number
        if (idNoField.getText().trim().isEmpty()) {
            errorMessage.append("ID number is required.\n");
        } else {
            try {
                int idNo = Integer.parseInt(idNoField.getText().trim());
                if (idNo <= 0) {
                    errorMessage.append("ID number must be positive.\n");
                }
            } catch (NumberFormatException e) {
                errorMessage.append("ID number must be a valid number.\n");
            }
        }

        // Check phone number
        if (phoneNoField.getText().trim().isEmpty()) {
            errorMessage.append("Phone number is required.\n");
        }

        // Check gender selection
        if (genderComboBox.getValue() == null) {
            errorMessage.append("Please select a gender.\n");
        }

        // Show errors if any
        if (errorMessage.length() > 0) {
            messageLabel.setText(errorMessage.toString());
            return false;
        }

        return true;
    }
}