package bony.booksfx.controller;

import bony.booksfx.dto.ContactDto;
import bony.booksfx.service.ContactService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddContactController {
    @FXML private TextField firstNameField;
    @FXML private TextField middleNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField phoneNo;
    @FXML private Label messageLabel;

    private ContactService contactService = new ContactService();

    @FXML
    private void saveContact() {
        try {
            ContactDto contact = new ContactDto();
            contact.setFirstName(firstNameField.getText());
            contact.setMiddleName(middleNameField.getText());
            contact.setLastName(lastNameField.getText());
            contact.setPhoneNo(phoneNo.getText());

            contactService.createContact(contact);

            messageLabel.setText("Contact saved!");
            clearForm();
        } catch (Exception e) {
            messageLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void viewContacts(javafx.event.ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/bony/booksfx/contact-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Contact List");
        } catch (Exception e) {
            messageLabel.setText("Error loading contact list");
        }
    }

    @FXML
    private void clearForm() {
        firstNameField.clear();
        middleNameField.clear();
        lastNameField.clear();
        phoneNo.clear();
        messageLabel.setText("");
    }
}