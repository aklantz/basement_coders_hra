package com.controllers;

import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.Shelter;
import com.model.TaskAssignment;
import com.model.TaskStatus;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * The controller for the Task Accepted view, which displays the full address, access notes and contact detail, which are shared once the volunteer has accepted the request.
 */
public class VolunteerTaskAcceptedController {

    @FXML private VolunteerNavController volunteerNavController;
    @FXML private Label referenceLabel;
    @FXML private Label statusTag;
    @FXML private Label streetLabel;
    @FXML private Label cityLabel;
    @FXML private Label accessLabel;
    @FXML private Label residentLabel;
    @FXML private Label contactLabel;
    @FXML private Label shelterLabel;
    @FXML private Label deliverLabel;
    @FXML private Button startButton;

    private AidRequest request;

    @FXML
    private void initialize() {
        volunteerNavController.setActive("tasks");
        request = VolunteerScreens.selectedRequest();
        if (request == null) {
            return;
        }
        TaskAssignment task = VolunteerScreens.selectedTask();

        referenceLabel.setText(RequestInfo.reference(request) + " · " + RequestInfo.householdName(request));
        boolean started = task != null && task.getStatus() == TaskStatus.ACCEPTED;
        boolean submitted = task != null && task.getStatus() == TaskStatus.COMPLETED;
        if (submitted) {
            statusTag.setText("DELIVERY SUBMITTED");
        } else if (started) {
            statusTag.setText("IN PROGRESS · ON THE WAY");
        } else {
            statusTag.setText("ACCEPTED · READY TO START");
        }
        startButton.setText(started ? "Mark task complete" : "Start");
        VolunteerScreens.show(startButton, !submitted);

        streetLabel.setText(RequestInfo.street(request));
        cityLabel.setText(RequestInfo.city(request));
        accessLabel.setText(RequestInfo.accessNotes(request));
        residentLabel.setText(RequestInfo.residentName(request));
        contactLabel.setText(RequestInfo.contact(request));

        Shelter shelter = ReliefApplication.getInstance().getSelectedShelter(request);
        shelterLabel.setText(shelter == null ? "Text before calling"
                : "Nearest suitable shelter: " + shelter.getName());
        deliverLabel.setText("Deliver: " + RequestInfo.needs(request) + ".");
    }
    

    @FXML
    private void btnDirectionsClicked() {
        VolunteerScreens.open("volunteer_directions", request);
    }

    @FXML
    private void btnStartClicked() {
        TaskAssignment task = VolunteerScreens.selectedTask();
        if (task != null && task.getStatus() == TaskStatus.ACCEPTED) {
            VolunteerScreens.open("volunteer_complete", request);
            return;
        }
        if (!ReliefApplication.getInstance().startTask(request.getRequestId())) {
            VolunteerScreens.showError("The task could not be started. Please try again.");
            return;
        }
        VolunteerScreens.open("volunteer_directions", request);
    }

    @FXML
    private void btnCantCompleteClicked() {
        VolunteerScreens.open("volunteer_cant_complete", request);
    }

    @FXML
    private void back() {
        VolunteerScreens.go("volunteer_tasks");
    }
}
