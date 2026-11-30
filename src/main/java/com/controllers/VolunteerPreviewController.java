package com.controllers;

import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.Volunteer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;


public class VolunteerPreviewController {

    @FXML private VolunteerNavController volunteerNavController;
    @FXML private Label referenceLabel;
    @FXML private Label matchLabel;
    @FXML private Label needsLabel;
    @FXML private Label householdLabel;
    @FXML private Label zipLabel;
    @FXML private Label urgencyLabel;
    @FXML private Label situationLabel;
    @FXML private Label popupTitle;
    @FXML private Label popupDetail;
    @FXML private Label reasonError;
    @FXML private StackPane acceptOverlay;
    @FXML private StackPane declineOverlay;
    @FXML private VBox reasonList;

    private final ToggleGroup reasonGroup = new ToggleGroup();
    private AidRequest request;

    @FXML
    private void initialize() {
        volunteerNavController.setActive("tasks");

        String[] reasons = {"Too far away", "Not available now",
                "Missing skills or supplies", "Safety concern", "Other"};
        for (String reason : reasons) {
            ToggleButton button = new ToggleButton(reason);
            button.setToggleGroup(reasonGroup);
            button.getStyleClass().add("reason-button");
            button.setMaxWidth(Double.MAX_VALUE);
            reasonList.getChildren().add(button);
        }

        request = VolunteerScreens.selectedRequest();
        if (request == null) {
            return;
        }
        Volunteer volunteer = ReliefApplication.getInstance().getCurrentVolunteer();
        String title = RequestInfo.title(request.getCategory());
        String zipAndDrive = RequestInfo.join("ZIP " + RequestInfo.zip(request),
                RequestInfo.drive(VolunteerRequests.driveMinutes(request)));

        referenceLabel.setText(RequestInfo.reference(request) + " · " + title);
        matchLabel.setText(volunteer.hasSkill(request.getCategory()) ? "Matches your skill" : "Open request");
        needsLabel.setText(RequestInfo.needs(request));
        householdLabel.setText(RequestInfo.household(request));
        zipLabel.setText(zipAndDrive);
        urgencyLabel.setText(RequestInfo.urgency(request));
        String situation = RequestInfo.situation(request);
        situationLabel.setText(situation);
        VolunteerScreens.show(situationLabel, !situation.isEmpty());

        popupTitle.setText(title + " · " + RequestInfo.reference(request));
        popupDetail.setText(RequestInfo.join(request.getHouseholdSize() + " people", zipAndDrive));
    }

    @FXML
    private void btnAcceptClicked() {
        acceptOverlay.setVisible(true);
    }

    @FXML
    private void btnNotNowClicked() {
        acceptOverlay.setVisible(false);
    }

    @FXML
    private void btnConfirmClicked() {
        if (!ReliefApplication.getInstance().acceptRequest(request.getRequestId())) {
            acceptOverlay.setVisible(false);
            VolunteerScreens.showError(
                    "This request could not be accepted. Someone else may have taken it already.");
            VolunteerScreens.go("volunteer_recommended");
            return;
        }
        VolunteerScreens.open("volunteer_task_accepted", request);
    }

    @FXML
    private void btnNotForMeClicked() {
        declineOverlay.setVisible(true);
    }

    @FXML
    private void btnKeepBrowsingClicked() {
        declineOverlay.setVisible(false);
    }

    @FXML
    private void btnSubmitReasonClicked() {
        ToggleButton chosen = (ToggleButton) reasonGroup.getSelectedToggle();
        if (chosen == null) {
            VolunteerScreens.show(reasonError, true);
            return;
        }
        ReliefApplication.getInstance().declineRequest(request.getRequestId(), chosen.getText());
        VolunteerScreens.go("volunteer_recommended");
    }

    @FXML
    private void back() {
        VolunteerScreens.go("volunteer_recommended");
    }
}
