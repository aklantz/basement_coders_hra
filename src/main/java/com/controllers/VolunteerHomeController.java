package com.controllers;

import java.io.IOException;
import java.time.LocalTime;
import com.hurricane.App;
import com.model.AidRequest;
import com.model.RecommendedRequest;
import com.model.ReliefApplication;
import com.model.TaskAssignment;
import com.model.TaskStatus;
import com.model.Volunteer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;

/**
   Volunteer's availability, any coordinator offer, the active task
 * and the top recommended request
 */
public class VolunteerHomeController {

    @FXML private VolunteerNavController volunteerNavController;
    @FXML private Label greetingLabel;
    @FXML private ToggleButton availableToggle;
    @FXML private Label availabilityLabel;
    @FXML private VBox offerCard;
    @FXML private Label offerTitle;
    @FXML private Label offerDetail;
    @FXML private VBox activeSection;
    @FXML private Label activeTag;
    @FXML private Label activeTitle;
    @FXML private Label activeDetail;
    @FXML private VBox recommendedList;

    private TaskAssignment activeTask;
    private TaskAssignment offerTask;

    @FXML
    private void initialize() {
        volunteerNavController.setActive("home");
        Volunteer volunteer = ReliefApplication.getInstance().getCurrentVolunteer();
        if (volunteer == null) {
            VolunteerScreens.goToLogin();
            return;
        }

        greetingLabel.setText(greeting() + ", " + RequestInfo.firstName(volunteer));
        availableToggle.setSelected(volunteer.isAvailable());
        showAvailability(volunteer);

        // The newest offer and the newest task that is still being worked on
        for (TaskAssignment task : ReliefApplication.getInstance().getMyTasks()) {
            if (task.isOffer() && task.getStatus() == TaskStatus.PENDING) {
                if (offerTask == null) {
                    offerTask = task;
                }
            } else if (task.getStatus() == TaskStatus.PENDING
                    || task.getStatus() == TaskStatus.ACCEPTED) {
                if (activeTask == null) {
                    activeTask = task;
                }
            }
        }

        if (offerTask != null) {
            AidRequest request = offerTask.getRequest();
            offerTitle.setText(RequestInfo.title(request.getCategory()) + " needed nearby");
            offerDetail.setText(RequestInfo.join(RequestInfo.household(request),
                    "ZIP " + RequestInfo.zip(request)));
            show(offerCard, true);
        }

        if (activeTask != null) {
            AidRequest request = activeTask.getRequest();
            activeTag.setText(activeTask.getStatus() == TaskStatus.ACCEPTED ? "IN PROGRESS" : "ACCEPTED");
            activeTitle.setText(RequestInfo.title(request.getCategory()) + " · "
                    + RequestInfo.householdName(request));
            activeDetail.setText(RequestInfo.join(
                    request.getHouseholdSize() + " people",
                    "ZIP " + RequestInfo.zip(request),
                    RequestInfo.drive(VolunteerRequests.driveMinutes(request))));
            show(activeSection, true);
        }

        loadRecommended(volunteer);
    }

    private void loadRecommended(Volunteer volunteer) {
        recommendedList.getChildren().clear();
        if (!volunteer.isAvailable()) {
            recommendedList.getChildren().add(RequestCards.messageCard(
                    "You’re unavailable. Turn on “Available now” to see new requests."));
            return;
        }
        recommendedList.getChildren().add(RequestCards.messageCard("Finding requests near you…"));
        VolunteerRequests.load(requests -> {
            recommendedList.getChildren().clear();
            if (requests.isEmpty()) {
                recommendedList.getChildren().add(RequestCards.messageCard(
                        "No open requests right now. Check back soon."));
                return;
            }
            RecommendedRequest top = requests.get(0);
            recommendedList.getChildren().add(RequestCards.buildCard(top,
                    () -> open("volunteer_preview", top.getRequest())));
        });
    }

    @FXML
    private void availabilityChanged() {
        Volunteer volunteer = ReliefApplication.getInstance().getCurrentVolunteer();
        if (volunteer == null) {
            return;
        }
        ReliefApplication.getInstance().setVolunteerAvailable(availableToggle.isSelected());
        showAvailability(volunteer);
        loadRecommended(volunteer);
    }

    private void showAvailability(Volunteer volunteer) {
        String zips = serviceZips(volunteer);
        if (zips.isEmpty()) {
            zips = "your area";
        }
        availabilityLabel.setText(volunteer.isAvailable()
                ? "Ready for requests in " + zips + "."
                : "Paused. You won’t get new requests until you turn this back on.");
    }

    @FXML
    private void btnViewActiveClicked() {
        if (activeTask != null) {
            open("volunteer_task_accepted", activeTask.getRequest());
        }
    }

    @FXML
    private void btnViewOfferClicked() {
        if (offerTask != null) {
            open("volunteer_offer", offerTask.getRequest());
        }
    }

    @FXML
    private void btnViewAllClicked() throws IOException {
        App.setRoot("volunteer_recommended");
    }

    private void open(String screen, AidRequest request) {
        VolunteerScreens.open(screen, request);
    }

    private void show(VBox box, boolean visible) {
        VolunteerScreens.show(box, visible);
    }

    /**
     * The volunteer's service ZIP codes, such as "29401, 29403". Volunteers who
     * saved a full street address show just the ZIP code from it.
     */
    static String serviceZips(Volunteer volunteer) {
        String home = volunteer.getHomeAddress() == null ? "" : volunteer.getHomeAddress().trim();
        if (home.isEmpty() || home.matches("[\\d,\\s]+")) {
            return home;
        }
        java.util.regex.Matcher zip = java.util.regex.Pattern.compile("\\b\\d{5}\\b").matcher(home);
        String last = "";
        while (zip.find()) {
            last = zip.group();
        }
        return last;
    }

    static String greeting() {
        int hour = LocalTime.now().getHour();
        if (hour < 12) {
            return "Good morning";
        }
        return hour < 18 ? "Good afternoon" : "Good evening";
    }
}
