package com.library.controller;

import com.library.dao.BookDAO;
import com.library.dao.BorrowDAO;
import com.library.model.BorrowRecord;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Shows active borrows; allows the librarian to mark a book as returned
 * and displays any overdue fine.
 */
public class ReturnsController implements Initializable {

    @FXML private TableView<BorrowRecord>            recordTable;
    @FXML private TableColumn<BorrowRecord, Integer> colId;
    @FXML private TableColumn<BorrowRecord, String>  colBook;
    @FXML private TableColumn<BorrowRecord, String>  colBorrower;
    @FXML private TableColumn<BorrowRecord, String>  colBorrowDate;
    @FXML private TableColumn<BorrowRecord, String>  colDueDate;
    @FXML private Label                              statusLabel;

    private final BorrowDAO borrowDAO = new BorrowDAO();
    private final BookDAO   bookDAO   = new BookDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colBook.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        colBorrower.setCellValueFactory(new PropertyValueFactory<>("borrowerName"));
        colBorrowDate.setCellValueFactory(new PropertyValueFactory<>("borrowDate"));
        colDueDate.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        loadActive();
    }

    private void loadActive() {
        List<BorrowRecord> list = borrowDAO.getActiveBorrows();
        recordTable.setItems(FXCollections.observableArrayList(list));
        statusLabel.setText(list.size() + " active borrow(s).");
    }

    @FXML
    private void handleReturn() {
        BorrowRecord rec = recordTable.getSelectionModel().getSelectedItem();
        if (rec == null) {
            showError("Select a borrow record from the table.");
            return;
        }

        double fine = borrowDAO.returnBook(rec.getId());
        bookDAO.incrementAvailable(rec.getBookId());

        if (fine > 0) {
            showInfo("Book returned. Overdue fine: $" + String.format("%.2f", fine));
        } else {
            showInfo("Book returned on time. No fine.");
        }
        loadActive();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText("Return Processed");
        a.showAndWait();
        statusLabel.setText("✔ " + msg);
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
