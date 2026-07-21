package com.library.controller;

import com.library.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * Main shell controller – swaps content panels via the side menu.
 */
public class DashboardController {

    @FXML private BorderPane mainPane;
    @FXML private Label      welcomeLabel;

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
        showBooks();   // default view
    }

    @FXML private void showBooks()      { loadPanel("/fxml/Books.fxml"); }
    @FXML private void showBorrow()     { loadPanel("/fxml/Borrow.fxml"); }
    @FXML private void showReturns()    { loadPanel("/fxml/Returns.fxml"); }
    @FXML private void showRecords()    { loadPanel("/fxml/Records.fxml"); }

    @FXML
    private void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/Login.fxml"));
            Stage stage = (Stage) mainPane.getScene().getWindow();
            stage.setTitle("Library Management System – Login");
            stage.setScene(new Scene(root, 420, 320));
            stage.setResizable(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private void loadPanel(String fxmlPath) {
        try {
            Parent panel = FXMLLoader.load(getClass().getResource(fxmlPath));
            mainPane.setCenter(panel);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
