package bony.booksfx.controller;

import bony.booksfx.dto.BookDto;
import bony.booksfx.service.BookService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.UUID;

public class BookController implements Initializable {

    // Form fields
    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<String> statusComboBox;

    // Buttons
    @FXML private Button saveButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;
    @FXML private Button refreshButton;

    // Table
    @FXML private TableView<BookDto> booksTable;
    @FXML private TableColumn<BookDto, UUID> isbnColumn;
    @FXML private TableColumn<BookDto, String> titleColumn;
    @FXML private TableColumn<BookDto, String> authorColumn;
    @FXML private TableColumn<BookDto, String> statusColumn;

    // Service and data
    private BookService bookService;
    private ObservableList<BookDto> booksList;
    private BookDto selectedBook;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        bookService = new BookService();
        booksList = FXCollections.observableArrayList();

        setupTable();
        setupForm();
        loadBooks();
    }

    private void setupTable() {
        // Set up table columns
        isbnColumn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        booksTable.setItems(booksList);

        // Handle row selection
        booksTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedBook = newVal;
            if (newVal != null) {
                fillForm(newVal);
                enableEditMode();
            }
        });
    }

    private void setupForm() {
        // Setup status combo box
        statusComboBox.getItems().addAll("AVAILABLE", "BORROWED", "RESERVED");
        statusComboBox.setValue("AVAILABLE");

        // Initially in create mode
        enableCreateMode();
    }

    @FXML
    private void handleSave() {
        try {
            BookDto book = new BookDto(
                    titleField.getText(),
                    authorField.getText(),
                    descriptionArea.getText(),
                    statusComboBox.getValue()
            );

            bookService.createBook(book);
            loadBooks();
            clearForm();
            showInfo("Book saved successfully!");

        } catch (Exception e) {
            showError("Error saving book: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedBook == null) return;

        try {
            BookDto book = new BookDto(
                    titleField.getText(),
                    authorField.getText(),
                    descriptionArea.getText(),
                    statusComboBox.getValue()
            );

            bookService.updateBook(selectedBook.getIsbn(), book);
            loadBooks();
            clearForm();
            showInfo("Book updated successfully!");

        } catch (Exception e) {
            showError("Error updating book: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedBook == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Book");
        confirm.setContentText("Are you sure you want to delete: " + selectedBook.getTitle() + "?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                bookService.deleteBook(selectedBook.getIsbn());
                loadBooks();
                clearForm();
                showInfo("Book deleted successfully!");

            } catch (Exception e) {
                showError("Error deleting book: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    @FXML
    private void handleRefresh() {
        loadBooks();
    }

    private void loadBooks() {
        try {
            booksList.clear();
            booksList.addAll(bookService.getAllBooks());
        } catch (Exception e) {
            showError("Error loading books: " + e.getMessage());
        }
    }

    private void fillForm(BookDto book) {
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        descriptionArea.setText(book.getDescription());
        statusComboBox.setValue(book.getStatus());
    }

    private void clearForm() {
        titleField.clear();
        authorField.clear();
        descriptionArea.clear();
        statusComboBox.setValue("AVAILABLE");

        selectedBook = null;
        booksTable.getSelectionModel().clearSelection();
        enableCreateMode();
    }

    private void enableCreateMode() {
        saveButton.setDisable(false);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void enableEditMode() {
        saveButton.setDisable(true);
        updateButton.setDisable(false);
        deleteButton.setDisable(false);
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.showAndWait();
    }
}