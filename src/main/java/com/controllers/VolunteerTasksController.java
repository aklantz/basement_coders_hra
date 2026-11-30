package com.controllers;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.RequestStatus;
import com.model.TaskAssignment;
import com.model.TaskStatus;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;

/**
 * The volunteer's active tasks and their completed tasks.
 */
public class VolunteerTasksController {

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("MMM d · h:mm a", Locale.US);

    @FXML private VolunteerNavController volunteerNavController;
    @FXML private ToggleButton activeButton;
    @FXML private ToggleButton completedButton;
    @FXML private VBox activeList;
    @FXML private VBox completedList;
    @FXML private VBox emptyList;

    private final ArrayList<TaskAssignment> active = new ArrayList<>();
    private final ArrayList<TaskAssignment> completed = new ArrayList<>();

    @FXML
    private void initialize() {
        volunteerNavController.setActive("tasks");
        if (ReliefApplication.getInstance().getCurrentVolunteer() == null) {
            VolunteerScreens.goToLogin();
            return;
        }

        for (TaskAssignment task : ReliefApplication.getInstance().getMyTasks()) {
            boolean confirmed = task.getStatus() == TaskStatus.COMPLETED
                    && task.getRequest().getStatus() == RequestStatus.FULFILLED;
            if (confirmed) {
                completed.add(task);
            } else if (!task.isOffer()) {
                active.add(task);
            }
        }

        for (TaskAssignment task : active) {
            activeList.getChildren().add(activeCard(task));
        }
        if (!active.isEmpty()) {
            activeList.getChildren().add(infoCard("Waiting for confirmation?",
                    "A submitted delivery stays active until the resident or coordinator confirms it."));
        }

        for (TaskAssignment task : completed) {
            completedList.getChildren().add(completedCard(task));
        }
        Label thanks = new Label(completed.isEmpty()
                ? "Completed tasks will appear here after residents confirm receipt."
                : "Thank you for showing up for your neighbors.");
        thanks.getStyleClass().add("hint");
        thanks.setWrapText(true);
        completedList.getChildren().add(thanks);

        activeButton.setText(active.isEmpty() ? "Active" : "Active (" + active.size() + ")");
        showActive();
    }

    private VBox activeCard(TaskAssignment task) {
        AidRequest request = task.getRequest();
        String status;
        if (task.getStatus() == TaskStatus.COMPLETED) {
            status = "AWAITING CONFIRMATION";
        } else if (task.getStatus() == TaskStatus.ACCEPTED) {
            status = "IN PROGRESS";
        } else {
            status = "ACCEPTED";
        }
        Button view = new Button("View task");
        view.getStyleClass().add("primary-button");
        view.setMaxWidth(Double.MAX_VALUE);
        String screen = task.getStatus() == TaskStatus.COMPLETED ? "volunteer_submitted" : "volunteer_task_accepted";
        view.setOnAction(event -> VolunteerScreens.open(screen, request));

        VBox card = new VBox(
                styled(new Label(status), "tag"),
                styled(new Label(RequestInfo.title(request.getCategory())), "card-title"),
                styled(new Label(RequestInfo.householdName(request) + " · "
                        + request.getHouseholdSize() + " people"), "subtitle"),
                styled(new Label(RequestInfo.reference(request) + " · ZIP " + RequestInfo.zip(request)), "hint"),
                styled(new Label(RequestInfo.join(RequestInfo.urgency(request),
                        RequestInfo.drive(VolunteerRequests.driveMinutes(request)))), "hint"),
                view);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox completedCard(TaskAssignment task) {
        AidRequest request = task.getRequest();
        Button view = new Button("View completed task");
        view.getStyleClass().add("secondary-button");
        view.setMaxWidth(Double.MAX_VALUE);
        view.setOnAction(event -> VolunteerScreens.open("volunteer_submitted", request));

        VBox card = new VBox(
                styled(new Label("COMPLETED"), "tag"),
                styled(new Label(RequestInfo.title(request.getCategory()) + " delivery"), "card-title"),
                styled(new Label(RequestInfo.householdName(request) + " · ZIP " + RequestInfo.zip(request)), "subtitle"),
                styled(new Label(RequestInfo.reference(request)), "hint"),
                styled(new Label(task.getCompletedAt() == null ? "Completed"
                        : "Completed " + WHEN.format(task.getCompletedAt())), "hint"),
                styled(new Label("Receipt confirmed by resident"), "confirm-text"),
                view);
        card.getStyleClass().add("card");
        return card;
    }

    
    private VBox infoCard(String title, String text) {
        Label body = styled(new Label(text), "subtitle");
        body.setWrapText(true);
        VBox card = new VBox(styled(new Label(title), "card-title"), body);
        card.getStyleClass().add("card");
        return card;
    }

    private Label styled(Label label, String styleClass) {
        label.getStyleClass().add(styleClass);
        label.setWrapText(true);
        return label;
    }

    @FXML
    private void showActive() {
        activeButton.setSelected(true);
        completedButton.setSelected(false);
        VolunteerScreens.show(activeList, !active.isEmpty());
        VolunteerScreens.show(emptyList, active.isEmpty());
        VolunteerScreens.show(completedList, false);
    }

    @FXML
    private void showCompleted() {
        activeButton.setSelected(false);
        completedButton.setSelected(true);
        VolunteerScreens.show(activeList, false);
        VolunteerScreens.show(emptyList, false);
        VolunteerScreens.show(completedList, true);
    }

    @FXML
    private void btnBrowseClicked() {
        VolunteerScreens.go("volunteer_recommended");
    }
}
