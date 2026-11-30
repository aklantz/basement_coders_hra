package com.controllers;

import java.util.Optional;
import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.TaskAssignment;
import com.model.TaskStatus;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

/** R21 Help is on the way, and the R22 receipt confirmation popup. */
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

    private AidRequest request;

    @FXML
    private void initialize() {
        request = ResidentScreens.selectedRequest();
        if (request == null) {
            return;
        }
        TaskAssignment task = ResidentScreens.activeTask(request);
        String volunteer = ResidentScreens.volunteerName(task);
        boolean delivered = task != null && task.getStatus() == TaskStatus.COMPLETED;

        locationLabel.setText(ResidentScreens.cityOf(ReliefApplication.getInstance().getCurrentUser()));
        referenceLabel.setText(RequestInfo.reference(request) + " · " + RequestInfo.needs(request));
        if (delivered) {
            acceptedLabel.setText(volunteer + " marked your delivery as complete");
            arrivalLabel.setText("Delivered " + ResidentScreens.when(task.getCompletedAt()));
            deliveryLabel.setText("Please confirm below once you have the supplies.");
        } else {
            acceptedLabel.setText(volunteer + " is on the way");
            arrivalLabel.setText(task == null || task.getAcceptedAt() == null ? ""
                    : "Updated " + ResidentScreens.when(task.getAcceptedAt()));
            deliveryLabel.setText("Keep your phone nearby. " + volunteer + " will contact you before arriving.");
        }
        needsLabel.setText(RequestInfo.needs(request));
        householdLabel.setText(RequestInfo.household(request));
        handoffLabel.setText(RequestInfo.accessNotes(request));
        volunteerLabel.setText(volunteer + " · Assigned volunteer");

        confirmationLabel.setText("Confirm your delivery from " + volunteer + ".");
        confirmationReference.setText(RequestInfo.reference(request));
        confirmationNeeds.setText(RequestInfo.needs(request));
    }

    @FXML
    private void confirmReceipt() {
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
    private void receiptReceived() {
        if (!ReliefApplication.getInstance().confirmMyReceipt(request.getRequestId())) {
            dismissReceipt();
            ResidentScreens.showMessage("Receipt confirmation",
                    "Your confirmation could not be saved. Please try again.");
            return;
        }
        ResidentScreens.go("request_fulfilled");
    }

    @FXML
    private void reportProblem() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Report a problem");
        dialog.setHeaderText("What went wrong with this delivery?\nFor immediate danger, call 911 in the US.");
        dialog.setContentText("Problem:");
        Optional<String> problem = dialog.showAndWait();
        if (!problem.isPresent() || problem.get().trim().isEmpty()) {
            return;
        }
        boolean saved = ReliefApplication.getInstance()
                .reportProblemWithMyRequest(request.getRequestId(), problem.get());
        dismissReceipt();
        ResidentScreens.showMessage("Report a problem", saved
                ? "Thanks. Your report was saved and a coordinator will follow up."
                : "Your report could not be saved. Please try again.");
    }

    @FXML private void back() { ResidentScreens.go("my_requests"); }
    @FXML private void openRequests() { ResidentScreens.go("my_requests"); }
    @FXML private void openHome() { ResidentScreens.go("user_home"); }
    @FXML private void openSafety() { ResidentScreens.go("safety"); }
    @FXML private void openAccount() { ResidentScreens.go("account"); }
}
