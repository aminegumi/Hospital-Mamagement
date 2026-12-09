package org.clinique.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.clinique.database.DatabaseUtil;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.util.ResourceBundle;

public class AuthenticationController implements Initializable {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ComboBox<String> ComboBox;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
            ComboBox.setItems(FXCollections.observableArrayList("Administrateur"));
    }

    @FXML
    private void handleResetButtonAction() {
        usernameField.clear();
        passwordField.clear();
    }

    @FXML
    private void handleLoginButtonAction() throws SQLException {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String selectedRole = ComboBox.getValue();
        if (username.isEmpty() || password.isEmpty() || selectedRole == null || selectedRole.isEmpty()) {
            showAlert("Error", "Please fill in all fields.");
            return;
        }
        // The historical screens have no role isolation. Permit only the local legacy admin.
        if (!"Administrateur".equals(selectedRole)) {
            showAlert("Error", "Legacy staff access is not available.");
            return;
        }
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT count(1) FROM administrateur WHERE username = ? AND password = ?")) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next() && result.getInt(1) == 1) navigateToDashboard(username);
                else showAlert("Error", "Invalid username or password.");
            }
        } catch (SQLException ex) {
            showAlert("Error", "Local demo database unavailable.");
        } finally {
            passwordField.clear();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void navigateToDashboard(String username) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/clinique/AdminPanelView.fxml"));
            Parent root = loader.load();

            AdminPanelController adminPanelController = loader.getController();
            adminPanelController.setWelcomeMessage(username);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Sbitarat Management");
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Unable to load the dashboard.");
        }
    }
}