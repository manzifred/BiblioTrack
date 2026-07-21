package com.library.controller;

import com.library.dao.BookDAO;
import com.library.model.Book;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Manages the Books panel: add, edit, delete, search.
 */
public class BooksController implements Initializable {

    // ── Table ─────────────────────────────────────────────────────────────────
    @FXML private TableView<Book>            bookTable;
    @FXML private TableColumn<Book, Integer> colId;
    @FXML private TableColumn<Book, String>  colTitle;
    @FXML private TableColumn<Book, String>  colAuthor;
    @FXML private TableColumn<Book, String>  colIsbn;
    @FXML private TableColumn<Book, String>  colCategory;
    @FXML private TableColumn<Book, Integer> colCopies;
    @FXML private TableColumn<Book, String>  colStatus;

    // ── Form ──────────────────────────────────────────────────────────────────
    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextField isbnField;
    @FXML private TextField categoryField;
    @FXML private TextField copiesField;
    @FXML private Label     statusLabel;

    // ── Search ────────────────────────────────────────────────────────────────
    @FXML private TextField         searchField;
    @FXML private ComboBox<String>  searchType;

    private final BookDAO bookDAO = new BookDAO();
    private Book selectedBook = null;

    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        colIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colCopies.setCellValueFactory(new PropertyValueFactory<>("totalCopies"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        searchType.setItems(FXCollections.observableArrayList("Title", "Author"));
        searchType.getSelectionModel().selectFirst();

        // row click → fill form
        bookTable.getSelectionModel().selectedItemProperty().addListener((obs, old, book) -> {
            if (book != null) fillForm(book);
        });

        loadBooks();
    }

    // ── Load ──────────────────────────────────────────────────────────────────

    private void loadBooks() {
        List<Book> books = bookDAO.getAllBooks();
        bookTable.setItems(FXCollections.observableArrayList(books));
        statusLabel.setText(books.size() + " book(s) found.");
    }

    // ── Search ────────────────────────────────────────────────────────────────

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) { loadBooks(); return; }
        List<Book> result = searchType.getValue().equals("Author")
            ? bookDAO.searchByAuthor(keyword)
            : bookDAO.searchByTitle(keyword);
        bookTable.setItems(FXCollections.observableArrayList(result));
        statusLabel.setText(result.size() + " result(s) for "" + keyword + """);
    }

    @FXML private void handleClearSearch() {
        searchField.clear();
        loadBooks();
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    @FXML
    private void handleAdd() {
        if (!validateForm()) return;
        Book book = buildBookFromForm();
        if (bookDAO.addBook(book)) {
            showInfo("Book added successfully.");
            clearForm();
            loadBooks();
        } else {
            showError("Failed to add book. Check if ISBN is unique.");
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedBook == null) { showError("Select a book from the table first."); return; }
        if (!validateForm()) return;
        Book book = buildBookFromForm();
        book.setId(selectedBook.getId());
        if (bookDAO.updateBook(book)) {
            showInfo("Book updated.");
            clearForm();
            loadBooks();
        } else {
            showError("Update failed.");
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedBook == null) { showError("Select a book to delete."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete "" + selectedBook.getTitle() + ""?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            if (bookDAO.deleteBook(selectedBook.getId())) {
                showInfo("Book deleted.");
                clearForm();
                loadBooks();
            } else {
                showError("Cannot delete – book may have active borrow records.");
            }
        }
    }

    @FXML private void handleClear() { clearForm(); }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void fillForm(Book book) {
        selectedBook = book;
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        isbnField.setText(book.getIsbn() != null ? book.getIsbn() : "");
        categoryField.setText(book.getCategory() != null ? book.getCategory() : "");
        copiesField.setText(String.valueOf(book.getTotalCopies()));
    }

    private void clearForm() {
        selectedBook = null;
        titleField.clear(); authorField.clear(); isbnField.clear();
        categoryField.clear(); copiesField.clear();
        bookTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        if (titleField.getText().trim().isEmpty() || authorField.getText().trim().isEmpty()) {
            showError("Title and Author are required.");
            return false;
        }
        try {
            int c = Integer.parseInt(copiesField.getText().trim());
            if (c < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showError("Copies must be a positive number.");
            return false;
        }
        return true;
    }

    private Book buildBookFromForm() {
        Book b = new Book();
        b.setTitle(titleField.getText().trim());
        b.setAuthor(authorField.getText().trim());
        b.setIsbn(isbnField.getText().trim());
        b.setCategory(categoryField.getText().trim());
        b.setTotalCopies(Integer.parseInt(copiesField.getText().trim()));
        return b;
    }

    private void showInfo(String msg)  { statusLabel.setText("✔ " + msg); }
    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
