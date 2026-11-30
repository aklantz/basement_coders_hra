package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

/** Controls the in-progress request and receipt confirmation screens. */
public class RequestInProgressController {
    @FXML private BorderPane mainContent;
    @FXML private StackPane receiptOverlay;
    @FXML private Label locationLabel;
    @FXML private Label referenceLabel;
    @FXML private Label acceptedLabel;
    @FXML private Label arrivalLabel;
    @FXML private Label deliveryLabel;
    @FXML private Label needsLabel;
    @FXML private Label householdLabel;
    @FXML private Label handoffLabel;
    @FXML private Label volunteerLabel;
    @FXML private Label confirmationLabel;
    @FXML private Label confirmationReference;
    @FXML private Label confirmationNeeds;

    @FXML
    private void confirmReceipt() {
        confirmationNeeds.setText(needsLabel.getText());
        confirmationReference.setText(referenceLabel.getText().split(" · ", 2)[0]);
        mainContent.setDisable(true);
        receiptOverlay.setManaged(true);
        receiptOverlay.setVisible(true);
    }

    @FXML
    private void dismissReceipt() {
        receiptOverlay.setVisible(false);
        receiptOverlay.setManaged(false);
        mainContent.setDisable(false);
    }

    @FXML
    private void receiptReceived() throws IOException {
        // R23 is a prototype screen; do not change a real request without its ID.
        if (App.class.getResource("request_fulfilled.fxml") != null) {
            App.setRoot("request_fulfilled");
        } else {
            showMessage("Receipt confirmation", "The fulfilled request screen is not available yet. No request has been changed.");
        }
    }

    @FXML
    private void reportProblem() {
        showMessage("Report a problem", "Problem reporting is not connected yet. For immediate danger, call 911 in the US.");
    }

    @FXML private void back() throws IOException { App.setRoot("request_assigned"); }
    @FXML private void openRequests() throws IOException { App.setRoot("my_requests"); }
    @FXML private void openHome() throws IOException { App.setRoot("user_home"); }
    @FXML private void openSafety() throws IOException { App.setRoot("safety"); }
    @FXML private void openAccount() throws IOException { App.setRoot("account"); }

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
