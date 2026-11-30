package com.controllers;

import java.util.ArrayList;
import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.ShelterDirectory;
import com.model.TaskAssignment;
import com.model.TaskStatus;
import com.model.Volunteer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Driving directions from the volunteer to the household.
 */
public class VolunteerDirectionsController {

    @FXML private Label titleLabel;
    @FXML private Label referenceLabel;
    @FXML private Label statusTag;
    @FXML private Label timeLabel;
    @FXML private Label addressLabel;
    @FXML private VBox stepsBox;

    private AidRequest request;

    @FXML
    private void initialize() {
        request = VolunteerScreens.selectedRequest();
        if (request == null) {
            return;
        }
        TaskAssignment task = VolunteerScreens.selectedTask();
        boolean started = task != null && task.getStatus() == TaskStatus.ACCEPTED;

        titleLabel.setText("Directions to " + RequestInfo.firstName(request.getRequester()));
        referenceLabel.setText(RequestInfo.reference(request) + " · "
                + (started ? "Delivery in progress" : "Not started yet"));
        statusTag.setText(started ? "DRIVING · TASK STARTED" : "PREVIEW · TASK NOT STARTED");
        addressLabel.setText(RequestInfo.street(request) + "\n" + RequestInfo.city(request));
        addStep("Loading directions…");

        String from = startingPoint(ReliefApplication.getInstance().getCurrentVolunteer());
        String to = request.getStreetAddress();
        Thread worker = new Thread(() -> {
            ArrayList<String> steps = new ArrayList<>();
            double minutes = Double.MAX_VALUE;
            try {
                steps = ReliefApplication.getInstance().getDirections(from, to);
                minutes = ShelterDirectory.getInstance().getDrivingMinutes(from, to);
            } catch (Exception exception) {
                steps = new ArrayList<>();
            }
            ArrayList<String> route = steps;
            double drive = minutes;
            Platform.runLater(() -> showRoute(route, drive));
        });
        worker.setDaemon(true);
        worker.start();
    }

    private void showRoute(ArrayList<String> steps, double minutes) {
        stepsBox.getChildren().clear();
        String drive = RequestInfo.drive(minutes);
        timeLabel.setWrapText(true);
        timeLabel.setText(drive.isEmpty() ? "Drive time unavailable" : drive);
        if (steps == null || steps.isEmpty()) {
            addStep("Directions are unavailable right now. Check your network connection and "
                    + "your service ZIP code, or use the address above in your maps app.");
            return;
        }
        for (int i = 0; i < steps.size(); i++) {
            addStep((i + 1) + "   " + steps.get(i));
        }
    }

    private void addStep(String text) {
        Label step = new Label(text);
        step.getStyleClass().add("step-text");
        step.setWrapText(true);
        stepsBox.getChildren().add(step);
    }


    static String startingPoint(Volunteer volunteer) {
        String home = volunteer == null || volunteer.getHomeAddress() == null
                ? "" : volunteer.getHomeAddress().trim();
        if (home.matches("[\\d,\\s]+")) {
            String[] zips = home.split("[,\\s]+");
            return zips.length > 0 ? zips[0] : home;
        }
        return home;
    }


    
    @FXML
    private void btnArrivedClicked() {
        TaskAssignment task = VolunteerScreens.selectedTask();
        if (task != null && task.getStatus() == TaskStatus.PENDING
                && !ReliefApplication.getInstance().startTask(request.getRequestId())) {
            VolunteerScreens.showError("The task could not be updated. Please try again.");
            return;
        }
        VolunteerScreens.open("volunteer_complete", request);
    }

    @FXML
    private void btnDetailsClicked() {
        VolunteerScreens.open("volunteer_task_accepted", request);
    }

    @FXML
    private void back() {
        VolunteerScreens.open("volunteer_task_accepted", request);
    }
}
