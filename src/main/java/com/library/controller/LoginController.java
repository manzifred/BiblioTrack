package com.library.controller;

import com.library.dao.UserDAO;
import com.library.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Handles the Login screen.
 */
public class LoginController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        User user = userDAO.login(username, password);
        if (user != null) {
            openDashboard(user);
        } else {
            errorLabel.setText("Invalid username or password.");
            passwordField.clear();
        }
    }

    private void openDashboard(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Dashboard.fxml"));
            Parent root = loader.load();

            DashboardController ctrl = loader.getController();
            ctrl.setCurrentUser(user);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setTitle("Library Management System – Dashboard");
            stage.setScene(new Scene(root, 900, 620));
            stage.setResizable(true);
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Error opening dashboard.");
        }
    }
}
