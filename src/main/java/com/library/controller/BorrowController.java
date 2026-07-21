package com.library.controller;

import com.library.dao.BookDAO;
import com.library.dao.BorrowDAO;
import com.library.model.Book;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Handles the Borrow-a-Book panel.
 */
public class BorrowController implements Initializable {

    @FXML private ComboBox<Book>   bookCombo;
    @FXML private TextField        borrowerField;
    @FXML private DatePicker       dueDatePicker;
    @FXML private Label            availabilityLabel;
    @FXML private Label            statusLabel;

    private final BookDAO   bookDAO   = new BookDAO();
    private final BorrowDAO borrowDAO = new BorrowDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        List<Book> books = bookDAO.getAllBooks();
        bookCombo.setItems(FXCollections.observableArrayList(books));

        // default due date = 14 days from today
        dueDatePicker.setValue(LocalDate.now().plusDays(14));

        bookCombo.getSelectionModel().selectedItemProperty().addListener((obs, old, book) -> {
            if (book != null) {
                availabilityLabel.setText("Available copies: " + book.getAvailable());
            }
        });
    }

    @FXML
    private void handleBorrow() {
        Book   book     = bookCombo.getValue();
        String borrower = borrowerField.getText().trim();
        LocalDate due   = dueDatePicker.getValue();

        // ── Validation ─────────────────────────────────────────────
        if (book == null)      { showError("Please select a book."); return; }
        if (borrower.isEmpty()){ showError("Borrower name is required."); return; }
        if (due == null)       { showError("Please choose a due date."); return; }
        if (due.isBefore(LocalDate.now())) { showError("Due date must be in the future."); return; }
        if (book.getAvailable() < 1) { showError("No copies available for this book."); return; }

        // ── Persist ────────────────────────────────────────────────
        boolean ok = bookDAO.decrementAvailable(book.getId())
                  && borrowDAO.borrowBook(book.getId(), borrower, due);

        if (ok) {
            statusLabel.setText("✔ "" + book.getTitle() + "" borrowed by " + borrower + ". Due: " + due);
            borrowerField.clear();
            dueDatePicker.setValue(LocalDate.now().plusDays(14));
            bookCombo.getSelectionModel().clearSelection();
            availabilityLabel.setText("Available copies: –");
            refreshBooks();
        } else {
            showError("Borrow operation failed. Please try again.");
        }
    }

    private void refreshBooks() {
        List<Book> books = bookDAO.getAllBooks();
        bookCombo.setItems(FXCollections.observableArrayList(books));
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
