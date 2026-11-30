package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

/** Controls the household screen. */
public class HouseholdController {
    @FXML private Label locationLabel;
    @FXML private Label summaryLabel;
    @FXML private Label member0Name;
    @FXML private Label member0Details;
    @FXML private Label member1Name;
    @FXML private Label member1Details;
    @FXML private Label member2Name;
    @FXML private Label member2Details;
    @FXML private Label member2Note;
    @FXML private Label member3Name;
    @FXML private Label member3Details;
    @FXML private Label member3Note;

    // These actions will be connected to the household forms when available.
    @FXML private void editMember0() { editMember(member0Name); }
    @FXML private void editMember1() { editMember(member1Name); }
    @FXML private void editMember2() { editMember(member2Name); }
    @FXML private void editMember3() { editMember(member3Name); }

    private void editMember(Label member) {
        showMessage("Edit " + member.getText(), "Member editing will be available with the household form.");
    }

    @FXML private void addMember() {
        showMessage("Add member", "The household member form is not available yet.");
    }

    @FXML private void safetyCheckIn() {
        showMessage("Safety check-in", "The safety check-in form is not available yet.");
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML private void openHome() throws IOException { App.setRoot("user_home"); }
    @FXML private void openRequests() throws IOException { App.setRoot("my_requests"); }
    @FXML private void openSafety() throws IOException { App.setRoot("safety"); }
    @FXML private void openAccount() throws IOException { App.setRoot("account"); }
}
