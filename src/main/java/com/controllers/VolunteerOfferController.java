package com.controllers;

import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.TaskAssignment;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
   Coordinator matched the volunteer to a
 * request and then the volunteer accepts or declines it.
 */
public class VolunteerOfferController {

    @FXML private VolunteerNavController volunteerNavController;
    @FXML private Label offerTitle;
    @FXML private Label needsLabel;
    @FXML private Label householdLabel;
    @FXML private Label zipLabel;
    @FXML private Label urgencyLabel;
    @FXML private Label situationLabel;

    private AidRequest request;

    @FXML
    private void initialize() {
        volunteerNavController.setActive("tasks");
        request = VolunteerScreens.selectedRequest();
        if (request == null) {
            return;
        }
        offerTitle.setText(RequestInfo.title(request.getCategory()) + " needed nearby");
        needsLabel.setText(RequestInfo.needs(request));
        householdLabel.setText(RequestInfo.household(request));
        zipLabel.setText(RequestInfo.join("ZIP " + RequestInfo.zip(request),
                RequestInfo.drive(VolunteerRequests.driveMinutes(request))));
        urgencyLabel.setText(RequestInfo.urgency(request));
        String situation = RequestInfo.situation(request);
        situationLabel.setText(situation);
        VolunteerScreens.show(situationLabel, !situation.isEmpty());
    }

    @FXML
    private void btnAcceptClicked() {
        if (!ReliefApplication.getInstance().acceptOffer(request.getRequestId())) {
            VolunteerScreens.showError("This offer could not be accepted. It may have been withdrawn.");
            VolunteerScreens.go("volunteer_home");
            return;
        }
        VolunteerScreens.open("volunteer_task_accepted", request);
    }

    @FXML
    private void btnDeclineClicked() {
        TaskAssignment task = VolunteerScreens.selectedTask();
        if (task != null) {
            ReliefApplication.getInstance().returnTask(request.getRequestId(), "Declined coordinator offer");
        }
        VolunteerScreens.go("volunteer_recommended");
    }

    @FXML
    private void back() {
        VolunteerScreens.go("volunteer_home");
    }
}
