package com.controllers;

import java.util.ArrayList;
import com.model.Household;
import com.model.HouseholdMember;
import com.model.ReliefApplication;
import com.model.SafetyStatus;
import com.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Your household */
public class HouseholdController {
    @FXML private Label locationLabel;
    @FXML private Label summaryLabel;
    @FXML private VBox memberList;

    @FXML
    private void initialize() {
        ReliefApplication app = ReliefApplication.getInstance();
        if (!app.isLoggedIn()) {
            ResidentScreens.goToLogin();
            return;
        }
        User user = app.getCurrentUser();
        locationLabel.setText(ResidentScreens.cityOf(user));

        Household household = app.getMyHousehold();
        ArrayList<HouseholdMember> members = household == null
                ? new ArrayList<HouseholdMember>() : household.getMembers();
        if (members.isEmpty()) {
            summaryLabel.setText("No members yet. Add the people and pets who live with you.");
            return;
        }

        int people = 0;
        int pets = 0;
        for (HouseholdMember member : members) {
            if (member.isPet()) {
                pets++;
            } else {
                people++;
            }
            memberList.getChildren().add(memberCard(member, household, user));
        }
        summaryLabel.setText(count(people, "person", "people") + " · " + count(pets, "pet", "pets")
                + ". Keep support needs up to date.");
    }

    private VBox memberCard(HouseholdMember member, Household household, User user) {
        Label name = new Label(member.getName());
        name.getStyleClass().add("card-title");

        Label details = new Label("Age " + member.getAge() + " · " + describe(member, user));
        details.getStyleClass().add("subtitle");
        details.setWrapText(true);

        VBox card = new VBox(10, name, details);
        card.getStyleClass().add("card");

        String noteText = null;
        if (member.getMedicalNote() != null && !member.getMedicalNote().trim().isEmpty()) {
            noteText = "Medical note · " + member.getMedicalNote().trim();
        } else if (member.isPet()) {
            noteText = "Pet";
        }
        if (noteText != null) {
            Label note = new Label(noteText);
            note.setWrapText(true);
            note.setStyle("-fx-background-color: #E5F0F2; -fx-background-radius: 8; -fx-padding: 10; "
                    + "-fx-font-weight: bold; -fx-text-fill: #142D45;");
            card.getChildren().add(note);
        }

        // Only show a status once someone has actually checked in as safe or needing help
        SafetyStatus status = household.getSafetyStatus(member.getName());
        if (status == SafetyStatus.SAFE || status == SafetyStatus.IN_NEED) {
            Label checkIn = new Label("Last check-in: " + statusText(status));
            checkIn.getStyleClass().add(status == SafetyStatus.SAFE ? "confirm-text" : "error-title");
            checkIn.setWrapText(true);
            card.getChildren().add(checkIn);
        }

        Button edit = new Button("Edit");
        edit.getStyleClass().add("secondary-button");
        edit.setMaxWidth(Button.USE_PREF_SIZE);
        edit.setPrefWidth(64);
        edit.setOnAction(event -> {
            AddHouseholdMemberController.editing = member;
            ResidentScreens.go("add_household_member");
        });
        card.getChildren().add(edit);
        return card;
    }

    /** "You", "Child", "Adult", "Older adult" or the kind of pet. */
    static String describe(HouseholdMember member, User user) {
        if (member.isPet()) {
            String type = member.getPetType();
            return type == null || type.trim().isEmpty() || type.equalsIgnoreCase("pet")
                    ? "Pet" : Character.toUpperCase(type.charAt(0)) + type.substring(1);
        }
        if (user != null && member.getName().equalsIgnoreCase(user.getFullName())) {
            return "You";
        }
        if (member.getAge() < 18) {
            return "Child";
        }
        return member.getAge() >= 65 ? "Older adult" : "Adult";
    }

    static String statusText(SafetyStatus status) {
        if (status == SafetyStatus.SAFE) {
            return "Safe";
        }
        return status == SafetyStatus.IN_NEED ? "Need help" : "Unknown";
    }

    private static String count(int number, String one, String many) {
        return number + " " + (number == 1 ? one : many);
    }

    @FXML private void addMember() {
        AddHouseholdMemberController.editing = null;
        ResidentScreens.go("add_household_member");
    }

    @FXML private void safetyCheckIn() { ResidentScreens.go("safety_check_in"); }
    @FXML private void openHome() { ResidentScreens.go("user_home"); }
    @FXML private void openRequests() { ResidentScreens.go("my_requests"); }
    @FXML private void openSafety() { ResidentScreens.go("safety"); }
    @FXML private void openAccount() { ResidentScreens.go("account"); }
}
