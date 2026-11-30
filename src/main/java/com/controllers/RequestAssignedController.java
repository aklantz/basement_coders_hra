package com.controllers;

import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.RequestStatus;
import com.model.TaskAssignment;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**Volunteer accepted the resident's request. */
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

    private AidRequest request;

    @FXML
    private void initialize() {
        request = ResidentScreens.selectedRequest();
        if (request == null) {
            return;
        }
        TaskAssignment task = ResidentScreens.activeTask(request);
        String volunteer = ResidentScreens.volunteerName(task);

        locationLabel.setText(ResidentScreens.cityOf(ReliefApplication.getInstance().getCurrentUser()));
        referenceLabel.setText(RequestInfo.reference(request) + " · " + RequestInfo.needs(request));
        acceptedLabel.setText(volunteer + " accepted your request");
        arrivalLabel.setText(task == null || task.getAssignedAt() == null ? "Waiting for an arrival time"
                : "Accepted " + ResidentScreens.when(task.getAssignedAt()));
        deliveryLabel.setText(volunteer + " will bring " + RequestInfo.needs(request).toLowerCase()
                + " and will contact you before arriving.");
        needsLabel.setText(RequestInfo.needs(request));
        householdLabel.setText(RequestInfo.household(request));
        handoffLabel.setText(RequestInfo.accessNotes(request));
        volunteerLabel.setText(volunteer + " · Assigned volunteer");
    }


    @FXML
    private void viewArrivalUpdate() {
        // Once the volunteer starts the trip it is "in progress"
        if (request.getStatus() == RequestStatus.IN_PROGRESS) {
            ResidentScreens.go("request_in_progress");
        } else if (request.getStatus() == RequestStatus.FULFILLED) {
            ResidentScreens.go("request_fulfilled");
        } else {
            ResidentScreens.showMessage("Arrival update", ResidentScreens.volunteerName(
                    ResidentScreens.activeTask(request))
                    + " hasn’t started the trip yet. You’ll see an update here once they’re on the way.");
        }
    }

    @FXML
    private void editRequest() {
        ResidentScreens.openDetail(referenceLabel, request);
    }

    @FXML private void back() { ResidentScreens.go("my_requests"); }
    @FXML private void openHome() { ResidentScreens.go("user_home"); }
    @FXML private void openSafety() { ResidentScreens.go("safety"); }
    @FXML private void openAccount() { ResidentScreens.go("account"); }
}
