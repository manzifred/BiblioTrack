package com.library.controller;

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
 * Read-only view of all borrow/return history.
 */
public class RecordsController implements Initializable {

    @FXML private TableView<BorrowRecord>            table;
    @FXML private TableColumn<BorrowRecord, Integer> colId;
    @FXML private TableColumn<BorrowRecord, String>  colBook;
    @FXML private TableColumn<BorrowRecord, String>  colBorrower;
    @FXML private TableColumn<BorrowRecord, String>  colBorrowDate;
    @FXML private TableColumn<BorrowRecord, String>  colDueDate;
    @FXML private TableColumn<BorrowRecord, String>  colReturnDate;
    @FXML private TableColumn<BorrowRecord, Double>  colFine;
    @FXML private TableColumn<BorrowRecord, String>  colStatus;
    @FXML private Label                              statusLabel;

    private final BorrowDAO borrowDAO = new BorrowDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colBook.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        colBorrower.setCellValueFactory(new PropertyValueFactory<>("borrowerName"));
        colBorrowDate.setCellValueFactory(new PropertyValueFactory<>("borrowDate"));
        colDueDate.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        colReturnDate.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        colFine.setCellValueFactory(new PropertyValueFactory<>("fine"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        load();
    }

    @FXML private void handleRefresh() { load(); }

    private void load() {
        List<BorrowRecord> list = borrowDAO.getAllRecords();
        table.setItems(FXCollections.observableArrayList(list));
        statusLabel.setText("Total records: " + list.size());
    }
}
