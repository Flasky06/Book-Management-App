package bony.booksfx.controller;

import bony.booksfx.dto.ContactDto;
import bony.booksfx.service.ContactService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class EditContactController {

    @FXML
    private Label contactIdLabel;

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField middleNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField phoneNoField;

    @FXML
    private Label messageLabel;

    private final ContactService contactService = new ContactService();
    private ContactDto currentContact; // The contact being edited
    private ContactDto originalContact; // Keep original data for reset functionality

    @FXML
    public void initialize() {
        // Clear any initial message
        messageLabel.setText("");
    }

    /**
     * Set the contact to be edited and populate the form
     */
    public void setContact(ContactDto contact) {
        this.currentContact = contact;
        // Create a copy for reset functionality
        this.originalContact = new ContactDto(
                contact.getId(),
                contact.getFirstName(),
                contact.getMiddleName(),
                contact.getLastName(),
                contact.getPhoneNo()
        );

        populateForm();
    }

    private void populateForm() {
        if (currentContact != null) {
            contactIdLabel.setText("ID: " + currentContact.getId().toString());
            firstNameField.setText(currentContact.getFirstName() != null ? currentContact.getFirstName() : "");
            middleNameField.setText(currentContact.getMiddleName() != null ? currentContact.getMiddleName() : "");
            lastNameField.setText(currentContact.getLastName() != null ? currentContact.getLastName() : "");
            phoneNoField.setText(currentContact.getPhoneNo() != null ? currentContact.getPhoneNo() : "");
        }
    }

    @FXML
    private void updateContact() {
        try {
            // Clear previous messages
            messageLabel.setText("");
            messageLabel.setStyle("-fx-text-fill: red;");

            // Validate input
            if (!validateInput()) {
                return;
            }

            if (currentContact == null) {
                messageLabel.setText("No contact selected for editing!");
                return;
            }

            // Create updated contact DTO with new values
            ContactDto updatedContact = new ContactDto();
            updatedContact.setFirstName(firstNameField.getText().trim());
            updatedContact.setMiddleName(middleNameField.getText().trim());
            updatedContact.setLastName(lastNameField.getText().trim());
            updatedContact.setPhoneNo(phoneNoField.getText().trim());

            // Update contact via service
            ContactDto result = contactService.updateContact(currentContact.getId(), updatedContact);

            // Update current contact with result
            currentContact = result;
            originalContact = new ContactDto(
                    result.getId(),
                    result.getFirstName(),
                    result.getMiddleName(),
                    result.getLastName(),
                    result.getPhoneNo()
            );

            // Show success message
            messageLabel.setText("Contact updated successfully!");
            messageLabel.setStyle("-fx-text-fill: green;");

            // Optional: Show success dialog and go back
            showSuccessAndGoBack();

        } catch (Exception e) {
            messageLabel.setText("Error updating contact: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showSuccessAndGoBack() {
        // Build full name for display
        String fullName = buildFullName(currentContact);

        // Show success alert
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText("Contact \"" + fullName + "\" updated successfully!");
        alert.showAndWait();

        // Go back to main view
        goBack();
    }

    private String buildFullName(ContactDto contact) {
        StringBuilder fullName = new StringBuilder();

        if (contact.getFirstName() != null && !contact.getFirstName().trim().isEmpty()) {
            fullName.append(contact.getFirstName().trim());
        }

        if (contact.getMiddleName() != null && !contact.getMiddleName().trim().isEmpty()) {
            if (fullName.length() > 0) fullName.append(" ");
            fullName.append(contact.getMiddleName().trim());
        }

        if (contact.getLastName() != null && !contact.getLastName().trim().isEmpty()) {
            if (fullName.length() > 0) fullName.append(" ");
            fullName.append(contact.getLastName().trim());
        }

        return fullName.toString().isEmpty() ? "Unnamed Contact" : fullName.toString();
    }

    @FXML
    private void resetForm() {
        if (originalContact != null) {
            // Reset to original values
            firstNameField.setText(originalContact.getFirstName() != null ? originalContact.getFirstName() : "");
            middleNameField.setText(originalContact.getMiddleName() != null ? originalContact.getMiddleName() : "");
            lastNameField.setText(originalContact.getLastName() != null ? originalContact.getLastName() : "");
            phoneNoField.setText(originalContact.getPhoneNo() != null ? originalContact.getPhoneNo() : "");

            messageLabel.setText("Form reset to original values.");
            messageLabel.setStyle("-fx-text-fill: blue;");
        } else {
            // Clear form
            firstNameField.clear();
            middleNameField.clear();
            lastNameField.clear();
            phoneNoField.clear();
            messageLabel.setText("");
        }
    }

    @FXML
    private void goBack() {
        try {
            // Load the contact management view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/bony/booksfx/contact-view.fxml"));
            Parent root = loader.load();

            // Get current stage
            Stage stage = (Stage) firstNameField.getScene().getWindow();

            // Set new scene
            stage.setScene(new Scene(root));
            stage.setTitle("Contact Management");

        } catch (IOException e) {
            System.err.println("Error loading contact view: " + e.getMessage());
            e.printStackTrace();

            // Show error alert
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Navigation Error");
            alert.setHeaderText(null);
            alert.setContentText("Could not return to main view: " + e.getMessage());
            alert.showAndWait();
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

        // Check phone number
        if (phoneNoField.getText().trim().isEmpty()) {
            errorMessage.append("Phone number is required.\n");
        }

        // Middle name is optional, so no validation needed

        // Show errors if any
        if (errorMessage.length() > 0) {
            messageLabel.setText(errorMessage.toString());
            return false;
        }

        return true;
    }
}