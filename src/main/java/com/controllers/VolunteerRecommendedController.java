package com.controllers;

import java.util.ArrayList;
import com.model.RecommendedRequest;
import com.model.ReliefApplication;
import com.model.RequestCategory;
import com.model.Volunteer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Every open request the volunteer can take,
 * with requests matching their skills first.
 */
public class VolunteerRecommendedController {

    @FXML private VolunteerNavController volunteerNavController;
    @FXML private Label skillsLabel;
    @FXML private VBox recommendedList;

    @FXML
    private void initialize() {
        volunteerNavController.setActive("tasks");
        Volunteer volunteer = ReliefApplication.getInstance().getCurrentVolunteer();
        if (volunteer == null) {
            VolunteerScreens.goToLogin();
            return;
        }

        skillsLabel.setText(skillsText(volunteer));

        if (!volunteer.isAvailable()) {
            recommendedList.getChildren().add(RequestCards.messageCard(
                    "You’re unavailable. Turn on “Available now” on the Home tab to see new requests."));
            return;
        }

        recommendedList.getChildren().add(RequestCards.messageCard("Finding requests near you…"));
        VolunteerRequests.load(requests -> {
            recommendedList.getChildren().clear();
            if (requests.isEmpty()) {
                recommendedList.getChildren().add(RequestCards.messageCard(
                        "No open requests right now. Check back soon."));
            }
            for (RecommendedRequest found : requests) {
                recommendedList.getChildren().add(RequestCards.buildCard(found,
                        () -> VolunteerScreens.open("volunteer_preview", found.getRequest())));
            }
        });
    }

    /** "Food · Water · Transport" */
    static String skillsText(Volunteer volunteer) {
        ArrayList<RequestCategory> skills = new ArrayList<>(volunteer.getSkills());
        if (skills.isEmpty() && volunteer.getSpecialty() != null) {
            skills.add(volunteer.getSpecialty());
        }
        if (skills.isEmpty()) {
            return "No skills added yet";
        }
        String[] names = new String[skills.size()];
        for (int i = 0; i < skills.size(); i++) {
            names[i] = RequestInfo.title(skills.get(i));
        }
        return RequestInfo.join(names);
    }
}
