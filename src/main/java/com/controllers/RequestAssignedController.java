package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

/** Controls the assigned request screen. */
public class RequestAssignedController {
    @FXML private Label locationLabel;
    @FXML private Label referenceLabel;
    @FXML private Label acceptedLabel;
    @FXML private Label arrivalLabel;
    @FXML private Label deliveryLabel;
    @FXML private Label needsLabel;
    @FXML private Label householdLabel;
    @FXML private Label handoffLabel;
    @FXML private Label volunteerLabel;

    @FXML
    private void back() throws IOException {
        App.setRoot("my_requests");
    }

    @FXML
    private void openHome() throws IOException {
        App.setRoot("user_home");
    }

    @FXML
    private void openSafety() throws IOException {
        App.setRoot("safety");
    }

    @FXML
    private void openAccount() throws IOException {
        App.setRoot("account");
    }

    @FXML
    private void viewArrivalUpdate() {
        // Connect to the arrival update screen when it is implemented.
        showMessage("Arrival update", "Arrival updates are not connected yet.");
    }

    @FXML
    private void editRequest() {
        // Existing request editing requires a selected request ID and permits
        // changes only before assignment. Do not bypass that restriction.
        showMessage("Edit request", "Assigned requests cannot currently be edited.");
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        if (referenceLabel.getScene() != null) {
            alert.initOwner(referenceLabel.getScene().getWindow());
        }
        alert.showAndWait();
    }
}
