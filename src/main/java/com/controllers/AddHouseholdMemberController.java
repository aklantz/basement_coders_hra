package com.controllers;

import com.model.HouseholdMember;
import com.model.ReliefApplication;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

/**
 * Add a member
 */
public class AddHouseholdMemberController {

    /** The member being edited */
    static HouseholdMember editing;

    @FXML private Label titleLabel;
    @FXML private TextField nameField;
    @FXML private TextField ageField;
    @FXML private ToggleButton petToggle;
    @FXML private Label petHint;
    @FXML private TextArea noteField;
    @FXML private Label errorLabel;
    @FXML private Button saveButton;

    @FXML
    private void initialize() {
        if (!ReliefApplication.getInstance().isLoggedIn()) {
            ResidentScreens.goToLogin();
            return;
        }
        if (editing != null) {
            titleLabel.setText("Edit member");
            saveButton.setText("Save changes");
            nameField.setText(editing.getName());
            nameField.setDisable(true);
            ageField.setText(String.valueOf(editing.getAge()));
            petToggle.setSelected(editing.isPet());
            noteField.setText(editing.getMedicalNote() == null ? "" : editing.getMedicalNote());
            togglePet();
        }
    }

    @FXML private void togglePet() {
        boolean pet = petToggle.isSelected();
        petHint.setText(pet ? "On · This member is an animal companion."
                : "Off · Turn on for an animal companion.");
        petToggle.setStyle("-fx-background-color: " + (pet ? "#087F7A" : "#C3D0D6")
                + "; -fx-background-radius: 20; -fx-padding: 3; -fx-alignment: "
                + (pet ? "CENTER_RIGHT" : "CENTER_LEFT") + ";");
    }

    @FXML private void saveMember() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Please enter a name.");
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageField.getText().trim());
            if (age < 0 || age > 130) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid age in whole years.");
            return;
        }

        String petType = petToggle.isSelected() ? "pet" : null;
        if (editing != null && editing.isPet() && petToggle.isSelected()) {
            petType = editing.getPetType();
        }
        String note = noteField.getText();

        ReliefApplication app = ReliefApplication.getInstance();
        boolean saved = editing == null
                ? app.addMemberToMyHousehold(name, age, petType, note)
                : app.updateMemberOfMyHousehold(editing.getName(), age, petType, note);
        if (!saved) {
            showError(editing == null
                    ? "This member could not be added. Someone with that name may already be in your household."
                    : "Your changes could not be saved. Please try again.");
            return;
        }
        editing = null;
        ResidentScreens.go("household");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
    }
    

    @FXML private void back() {
        editing = null;
        ResidentScreens.go("household");
    }
}
