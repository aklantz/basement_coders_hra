package com.controllers;

import java.util.LinkedHashMap;
import java.util.Map;
import com.model.Household;
import com.model.HouseholdMember;
import com.model.ReliefApplication;
import com.model.SafetyStatus;
import com.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** latest status for every household member */
public class SafetyCheckInController {

    private static final String SELECTED = "-fx-background-color: #087F7A; -fx-text-fill: white; "
            + "-fx-background-radius: 8; -fx-font-size: 11px; -fx-font-weight: bold; "
            + "-fx-padding: 9 10; -fx-cursor: hand;";
    private static final String NOT_SELECTED = "-fx-background-color: #E5F0F2; -fx-text-fill: #142D45; "
            + "-fx-background-radius: 8; -fx-font-size: 11px; -fx-font-weight: bold; "
            + "-fx-padding: 9 10; -fx-cursor: hand;";

    @FXML private VBox memberList;
    @FXML private Label errorLabel;

    /** Each member's name and the buttons used to pick their status. */
    private final Map<String, ToggleGroup> choices = new LinkedHashMap<>();
    private Household household;

    @FXML
    private void initialize() {
        ReliefApplication app = ReliefApplication.getInstance();
        if (!app.isLoggedIn()) {
            ResidentScreens.goToLogin();
            return;
        }
        household = app.getMyHousehold();
        if (household == null || household.getMembers().isEmpty()) {
            Label empty = new Label("No household members yet. Add them on the Household screen first.");
            empty.getStyleClass().add("subtitle");
            empty.setWrapText(true);
            memberList.getChildren().add(empty);
            return;
        }
        User user = app.getCurrentUser();
        for (HouseholdMember member : household.getMembers()) {
            memberList.getChildren().add(memberCard(member, user));
        }
    }

    private VBox memberCard(HouseholdMember member, User user) {
        Label name = new Label(member.getName());
        name.getStyleClass().add("card-title");
        String details = HouseholdController.describe(member, user) + " · Age " + member.getAge();
        if (member.getMedicalNote() != null && !member.getMedicalNote().trim().isEmpty()) {
            details += " · " + member.getMedicalNote().trim();
        }
        Label info = new Label(details);
        info.getStyleClass().add("hint");
        info.setWrapText(true);

        ToggleGroup group = new ToggleGroup();
        HBox buttons = new HBox(6,
                statusButton("Safe", SafetyStatus.SAFE, group),
                statusButton("Need help", SafetyStatus.IN_NEED, group),
                statusButton("Unknown", SafetyStatus.UNKNOWN, group));

        // Start on the member's last saved status (Unknown if never checked in)
        SafetyStatus current = member.getSafetyStatus() == null ? SafetyStatus.UNKNOWN : member.getSafetyStatus();
        for (Toggle toggle : group.getToggles()) {
            toggle.setSelected(toggle.getUserData() == current);
        }
        // Keep one button selected and recolor the buttons when the choice changes
        group.selectedToggleProperty().addListener((observable, oldChoice, newChoice) -> {
            if (newChoice == null && oldChoice != null) {
                oldChoice.setSelected(true);
            }
            restyle(group);
        });
        restyle(group);
        choices.put(member.getName(), group);

        VBox card = new VBox(10, name, info, buttons);
        card.getStyleClass().add("card");
        return card;
    }

    private ToggleButton statusButton(String text, SafetyStatus status, ToggleGroup group) {
        ToggleButton button = new ToggleButton(text);
        button.setUserData(status);
        button.setToggleGroup(group);
        return button;
    }

    private void restyle(ToggleGroup group) {
        for (Toggle toggle : group.getToggles()) {
            ((ToggleButton) toggle).setStyle(toggle.isSelected() ? SELECTED : NOT_SELECTED);
        }
    }

    @FXML
    private void saveCheckIn() {
        if (household == null || choices.isEmpty()) {
            ResidentScreens.go("household");
            return;
        }
        ReliefApplication app = ReliefApplication.getInstance();
        for (Map.Entry<String, ToggleGroup> choice : choices.entrySet()) {
            SafetyStatus status = (SafetyStatus) choice.getValue().getSelectedToggle().getUserData();
            if (!app.checkInHouseholdMember(household.getHouseholdName(), choice.getKey(), status)) {
                errorLabel.setText("The check-in for " + choice.getKey() + " could not be saved. Please try again.");
                errorLabel.setManaged(true);
                errorLabel.setVisible(true);
                return;
            }
        }
        ResidentScreens.go("household");
    }

    @FXML private void back() { ResidentScreens.go("household"); }
}
