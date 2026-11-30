package com.controllers;

import java.util.ArrayList;
import java.util.Optional;
import com.model.AccountStatus;
import com.model.ReliefApplication;
import com.model.RequestCategory;
import com.model.Volunteer;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;

/**
 *  Volunteer profile - contact details, skills, service ZIP codes and availability
 */
public class VolunteerProfileController {

    @FXML private VolunteerNavController volunteerNavController;
    @FXML private Label nameLabel;
    @FXML private Label statusLabel;
    @FXML private Label emailLabel;
    @FXML private Label phoneLabel;
    @FXML private Label skillsLabel;
    @FXML private Label zipLabel;
    @FXML private ToggleButton availableToggle;
    @FXML private Label availabilityLabel;

    private Volunteer volunteer;

    @FXML
    private void initialize() {
        volunteerNavController.setActive("account");
        volunteer = ReliefApplication.getInstance().getCurrentVolunteer();
        if (volunteer == null) {
            VolunteerScreens.goToLogin();
            return;
        }
        showProfile();
    }

    private void showProfile() {
        nameLabel.setText(volunteer.getFullName());
        statusLabel.setText(volunteer.getAccountStatus() == AccountStatus.ACTIVE
                ? "Approved volunteer" : "Approval pending");
        emailLabel.setText(volunteer.getEmailAddress());
        phoneLabel.setText(volunteer.getPhoneNumber());
        skillsLabel.setText(VolunteerRecommendedController.skillsText(volunteer));
        zipLabel.setText(zips());
        availableToggle.setSelected(volunteer.isAvailable());
        availabilityLabel.setText(volunteer.isAvailable()
                ? "Ready for requests in " + zips() + "."
                : "Paused. You won’t get new requests until you turn this back on.");
    }

    private String zips() {
        String zips = VolunteerHomeController.serviceZips(volunteer);
        return zips.isEmpty() ? "No ZIP codes added" : zips;
    }

    @FXML
    private void availabilityChanged() {
        ReliefApplication.getInstance().setVolunteerAvailable(availableToggle.isSelected());
        showProfile();
    }

    @FXML
    private void btnEditSkillsClicked() {
        VBox boxes = new VBox(10);
        ArrayList<CheckBox> checks = new ArrayList<>();
        for (RequestCategory category : RequestCategory.values()) {
            CheckBox check = new CheckBox(RequestInfo.title(category));
            check.setSelected(volunteer.hasSkill(category));
            check.setUserData(category);
            checks.add(check);
            boxes.getChildren().add(check);
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit skills");
        dialog.setHeaderText("What can you safely help with?");
        dialog.getDialogPane().setContent(boxes);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> answer = dialog.showAndWait();
        if (!answer.isPresent() || answer.get() != ButtonType.OK) {
            return;
        }

        ArrayList<RequestCategory> skills = new ArrayList<>();
        for (CheckBox check : checks) {
            if (check.isSelected()) {
                skills.add((RequestCategory) check.getUserData());
            }
        }
        if (skills.isEmpty()) {
            VolunteerScreens.showError("Choose at least one skill.");
            return;
        }
        if (!ReliefApplication.getInstance().updateVolunteerSkills(skills)) {
            VolunteerScreens.showError("Your skills could not be saved.");
        }
        showProfile();
    }

    @FXML
    private void btnEditZipClicked() {
        TextInputDialog dialog = new TextInputDialog(VolunteerHomeController.serviceZips(volunteer));
        dialog.setTitle("Edit ZIP codes");
        dialog.setHeaderText("Which ZIP codes can you serve?");
        dialog.setContentText("ZIP codes (separate with commas):");
        Optional<String> answer = dialog.showAndWait();
        if (!answer.isPresent()) {
            return;
        }
        String zips = answer.get().trim();
        if (!zips.matches("\\d{5}(\\s*,\\s*\\d{5})*")) {
            VolunteerScreens.showError("Enter 5-digit ZIP codes separated by commas, such as 29401, 29403.");
            return;
        }
        if (!ReliefApplication.getInstance().updateVolunteerZipCodes(zips)) {
            VolunteerScreens.showError("Your ZIP codes could not be saved.");
        }
        showProfile();
    }

    @FXML
    private void btnSignOutClicked() {
        ReliefApplication.getInstance().logout();
        RequestInfo.selected = null;
        VolunteerScreens.go("splashscreen");
    }
}
