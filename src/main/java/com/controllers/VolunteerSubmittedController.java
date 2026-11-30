package com.controllers;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import com.model.AidRequest;
import com.model.TaskAssignment;
import javafx.fxml.FXML;
import javafx.scene.control.Label;


public class VolunteerSubmittedController {

    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a", Locale.US);

    @FXML private Label submittedLabel;
    @FXML private Label notifyLabel;
    @FXML private Label referenceLabel;
    @FXML private Label itemsLabel;
    @FXML private Label noteLabel;
    @FXML private Label photoLabel;

    @FXML
    private void initialize() {
        AidRequest request = VolunteerScreens.selectedRequest();
        if (request == null) {
            return;
        }
        TaskAssignment task = VolunteerScreens.selectedTask();

        submittedLabel.setText(task == null || task.getCompletedAt() == null
                ? "Your delivery was submitted."
                : "Your delivery was submitted " + WHEN.format(task.getCompletedAt()) + ".");
        notifyLabel.setText("We’ll notify you when " + RequestInfo.firstName(request.getRequester())
                + " confirms receipt or reports a problem.");
        referenceLabel.setText(RequestInfo.reference(request));

        
        
        String[] lines = task == null ? new String[0] : task.getNote().split("\n");
        itemsLabel.setText(lines.length > 0 ? lines[0].replace("Delivered: ", "") : RequestInfo.needs(request));
        String note = lines.length > 1 ? lines[1].trim() : "";
        noteLabel.setText(note);
        VolunteerScreens.show(noteLabel, !note.isEmpty());
        photoLabel.setText(lines.length > 2 ? lines[2] : "Photo: not added");
    }

    @FXML
    private void btnHomeClicked() {
        VolunteerScreens.go("volunteer_home");
    }

    @FXML
    private void btnBrowseClicked() {
        VolunteerScreens.go("volunteer_recommended");
    }
}
