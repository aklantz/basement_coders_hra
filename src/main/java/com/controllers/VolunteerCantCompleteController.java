package com.controllers;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import com.model.AidRequest;
import com.model.ReliefApplication;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

/**
 * Volunteer gives the task back with a reason,
 * and the request goes back into the open list for someone else
 */
public class VolunteerCantCompleteController {

    private static final String[] REASONS = {"Safety concern", "Road blocked or flooded",
            "Vehicle problem", "Not available anymore", "Missing supplies", "Other"};

    @FXML private Label referenceLabel;
    @FXML private Label requestTag;
    @FXML private Label reasonLabel;
    @FXML private TextArea noteArea;
    @FXML private Label errorLabel;

    private AidRequest request;

    @FXML
    private void initialize() {
        request = VolunteerScreens.selectedRequest();
        if (request == null) {
            return;
        }
        referenceLabel.setText(RequestInfo.reference(request) + " · " + RequestInfo.householdName(request));
        requestTag.setText((RequestInfo.reference(request) + " · "
                + RequestInfo.title(request.getCategory())).toUpperCase(Locale.US));
    }

    @FXML
    private void btnChangeReasonClicked() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(reasonLabel.getText(), Arrays.asList(REASONS));
        dialog.setTitle("Reason");
        dialog.setHeaderText("Why can’t you complete this task?");
        dialog.setContentText("Reason:");
        Optional<String> chosen = dialog.showAndWait();
        chosen.ifPresent(reasonLabel::setText);
    }

    @FXML
    private void btnReturnClicked() {
        String reason = reasonLabel.getText();
        String note = noteArea.getText().trim();
        String saved = note.isEmpty() ? reason : reason + ": " + note;
        if (!ReliefApplication.getInstance().returnTask(request.getRequestId(), saved)) {
            errorLabel.setText("The task could not be returned. It may already be completed.");
            VolunteerScreens.show(errorLabel, true);
            return;
        }
        VolunteerScreens.go("volunteer_tasks");
    }

    @FXML
    private void btnKeepClicked() {
        VolunteerScreens.open("volunteer_task_accepted", request);
    }
}
