package bony.booksfx.controller;

import bony.booksfx.dto.ContactDto;
import bony.booksfx.service.ContactService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.util.List;

public class ContactController {

    @FXML
    private TableView<ContactDto> contactTable;

    @FXML
    private TableColumn<ContactDto, String> firstNameCol;

    @FXML
    private TableColumn<ContactDto, String> middleNameCol;

    @FXML
    private TableColumn<ContactDto, String> lastNameCol;

    @FXML
    private TableColumn<ContactDto, String> phoneNoCol;

    @FXML
    private TableColumn<ContactDto, Void> editColumn;

    @FXML
    private TableColumn<ContactDto, Void> deleteColumn;

    private final ContactService contactService = new ContactService();

    @FXML
    public void initialize() {
        // Set up table columns with proper generic types
        firstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        middleNameCol.setCellValueFactory(new PropertyValueFactory<>("middleName"));
        lastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        phoneNoCol.setCellValueFactory(new PropertyValueFactory<>("phoneNo"));

        // Setup action columns
        setupActionColumns();

        // Load data from backend
        loadContacts();
    }

    private void setupActionColumns() {
        // Setup Edit Column
        editColumn.setCellFactory(new Callback<TableColumn<ContactDto, Void>, TableCell<ContactDto, Void>>() {
            @Override
            public TableCell<ContactDto, Void> call(TableColumn<ContactDto, Void> param) {
                return new TableCell<ContactDto, Void>() {
                    private final Button editButton = new Button("Edit");

                    {
                        editButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 12px;");
                        editButton.setOnAction(event -> {
                            ContactDto contact = getTableView().getItems().get(getIndex());
                            handleEditAction(contact);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(editButton);
                        }
                    }
                };
            }
        });

        // Setup Delete Column
        deleteColumn.setCellFactory(new Callback<TableColumn<ContactDto, Void>, TableCell<ContactDto, Void>>() {
            @Override
            public TableCell<ContactDto, Void> call(TableColumn<ContactDto, Void> param) {
                return new TableCell<ContactDto, Void>() {
                    private final Button deleteButton = new Button("Delete");

                    {
                        deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-size: 12px;");
                        deleteButton.setOnAction(event -> {
                            ContactDto contact = getTableView().getItems().get(getIndex());
                            handleDeleteAction(contact);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(deleteButton);
                        }
                    }
                };
            }
        });
    }

    private void handleEditAction(ContactDto contact) {
        try {
            // Load the edit contact FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/bony/booksfx/edit-contact-view.fxml"));
            Parent root = loader.load();

            // Get the controller and set the contact data
            EditContactController editController = loader.getController();
            editController.setContact(contact);

            // Get current stage
            Stage stage = (Stage) contactTable.getScene().getWindow();

            // Set new scene
            stage.setScene(new Scene(root));
            stage.setTitle("Edit Contact");

        } catch (IOException e) {
            System.err.println("Error loading edit contact view: " + e.getMessage());
            e.printStackTrace();

            // Show error to user
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Navigation Error");
            alert.setContentText("Could not open edit window: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void handleDeleteAction(ContactDto contact) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Contact");
        confirm.setHeaderText("Confirm Deletion");

        String fullName = buildFullName(contact);
     //   confirm.setContentText("Are you sure you want to delete: \"" + fullName + "\"?");

       // if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                contactService.deleteContact(contact.getId());
                loadContacts(); // Refresh the table

               // showInfo("Contact \"" + fullName + "\" deleted successfully!");

            } catch (Exception e) {
                showError("Error deleting contact: " + e.getMessage());
            }
       // }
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

    private void loadContacts() {
        try {
            List<ContactDto> contacts = contactService.getAllContacts();
            ObservableList<ContactDto> observableList = FXCollections.observableArrayList(contacts);
            contactTable.setItems(observableList);

        } catch (Exception e) {
            System.err.println("Error loading contacts: " + e.getMessage());
            e.printStackTrace();
            showError("Error loading contacts: " + e.getMessage());
        }
    }

    @FXML
    private void addNewContact() {
        try {
            // Load the add contact view
            FXMLLoader loader = new FXMLLoader(getClass()
                    .getResource("/bony/booksfx/add-contact-view.fxml"));
            Parent root = loader.load();

            // Get current stage
            Stage stage = (Stage) contactTable.getScene().getWindow();

            // Set new scene
            stage.setScene(new Scene(root));
            stage.setTitle("Add New Contact");

        } catch (IOException e) {
            System.err.println("Error loading add contact view: " + e.getMessage());
            e.printStackTrace();
            showError("Error opening add contact window: " + e.getMessage());
        }
    }

    @FXML
    private void refreshContacts() {
        loadContacts();
        showInfo("Contact list refreshed!");
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}