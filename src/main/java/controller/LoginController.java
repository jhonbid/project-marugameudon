package main.java.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import main.java.database.PenggunaDAO;
import main.java.model.Pengguna;
import main.java.view.Main;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button signInButton;

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    @FXML
    private void handleSignIn() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Username and password cannot be empty!");
            return;
        }

        Pengguna pengguna;
        try {
            pengguna = penggunaDAO.login(username.trim(), password);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Cannot connect to the database:\n" + e.getMessage());
            return;
        }
        if (pengguna == null) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password.");
            return;
        }

        try {
            Stage stage = (Stage) signInButton.getScene().getWindow();
            Main.showDashboard(stage, pengguna);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to open the main window.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
