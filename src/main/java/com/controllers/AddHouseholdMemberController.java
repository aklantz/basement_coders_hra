package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

/** Controls the add household member form. */
public class AddHouseholdMemberController {
    @FXML private TextField nameField;
    @FXML private TextField ageField;
    @FXML private ToggleButton petToggle;
    @FXML private Label petHint;
    @FXML private TextArea noteField;
    @FXML private Label errorLabel;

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
        try {
            int age = Integer.parseInt(ageField.getText().trim());
            if (age < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showError("Please enter a valid age in whole years.");
            return;
        }
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        // Household persistence will be connected during backend integration.
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Save member");
        alert.setHeaderText(null);
        alert.setContentText("The form is valid. Household saving is not connected yet.");
        alert.showAndWait();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
    }

    @FXML private void back() throws IOException {
        App.setRoot("household");
    }
}
