package com.controllers;

import java.time.LocalDateTime;
import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.ResidentRequests;
import com.model.TaskAssignment;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**Resident confirmed they received the delivery. */
public class RequestFulfilledController {
    @FXML private Label locationLabel;
    @FXML private Label referenceLabel;
    @FXML private Label receiptDateLabel;
    @FXML private Label receiptMessageLabel;
    @FXML private Label needsLabel;
    @FXML private Label householdLabel;
    @FXML private Label handoffLabel;

    @FXML
    private void initialize() {
        AidRequest request = ResidentScreens.selectedRequest();
        if (request == null) {
            return;
        }
        locationLabel.setText(ResidentScreens.cityOf(ReliefApplication.getInstance().getCurrentUser()));
        referenceLabel.setText(RequestInfo.reference(request) + " · " + RequestInfo.needs(request));
        receiptDateLabel.setText(ResidentScreens.when(receivedAt(request)));
        receiptMessageLabel.setText("You confirmed that " + RequestInfo.needs(request).toLowerCase()
                + " were received. Thank you for keeping us updated.");
        needsLabel.setText(RequestInfo.needs(request));
        householdLabel.setText(RequestInfo.household(request));
        handoffLabel.setText(RequestInfo.accessNotes(request));
    }

    /** When the resident confirmed receipt, or when the volunteer finished */
    private LocalDateTime receivedAt(AidRequest request) {
        String saved = ResidentRequests.details(request).getProperty("receivedAt", "");
        try {
            if (!saved.isEmpty()) {
                return LocalDateTime.parse(saved);
            }
        } catch (RuntimeException exception) {
            
        }
        TaskAssignment task = ResidentScreens.activeTask(request);
        return task == null ? null : task.getCompletedAt();
    }

    @FXML private void createAnother() { ResidentScreens.go("request_relief"); }
    @FXML private void back() { ResidentScreens.go("my_requests"); }
    @FXML private void openHome() { ResidentScreens.go("user_home"); }
    @FXML private void openRequests() { ResidentScreens.go("my_requests"); }
    @FXML private void openSafety() { ResidentScreens.go("safety"); }
    @FXML private void openAccount() { ResidentScreens.go("account"); }
}
