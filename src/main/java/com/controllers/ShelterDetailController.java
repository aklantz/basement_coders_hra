package com.controllers;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import com.hurricane.App;
import com.model.ReliefApplication;
import com.model.Shelter;
import com.model.ShelterStatus;
import com.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Displays the selected shelter using the current shelter directory data. */
public class ShelterDetailController {
    @FXML private Label locationLabel, titleLabel, nameLabel, statusLabel;
    @FXML private Label capacityLabel, occupancyLabel, updatedLabel, addressLabel;
    @FXML private Label petLabel, medicalLabel;
    @FXML private Button directionsButton, checkInButton;
    private Shelter shelter;

    @FXML private void initialize() {
        User user = ReliefApplication.getInstance().getCurrentUser();
        locationLabel.setMaxWidth(115);
        locationLabel.setWrapText(true);
        locationLabel.setText(user == null || user.getHomeAddress() == null
                ? "Location not set" : user.getHomeAddress());
        UUID id = ShelterListController.getSelectedShelterId();
        for (Shelter item : ReliefApplication.getInstance().getAllShelters()) {
            if (item != null && id != null && id.equals(item.getResourceId())) {
                shelter = item;
                break;
            }
        }
        if (shelter == null) {
            titleLabel.setText("Shelter unavailable");
            nameLabel.setText("Return to the shelter list and select a shelter.");
            for (Label label : new Label[]{statusLabel, capacityLabel, occupancyLabel,
                    updatedLabel, addressLabel, petLabel, medicalLabel}) label.setText("—");
            directionsButton.setDisable(true);
            checkInButton.setDisable(true);
            return;
        }
        titleLabel.setText(shelter.getName());
        nameLabel.setText("Shelter details");
        boolean available = shelter.getStatus() == ShelterStatus.OPEN
                && shelter.getRemainingCapacity() > 0;
        statusLabel.setText(available ? "OPEN · SPACE REPORTED" : String.valueOf(shelter.getStatus()));
        if (!available) statusLabel.setStyle("-fx-background-color: #fff0d5; -fx-text-fill: #94600d;");
        capacityLabel.setText(shelter.getRemainingCapacity() + " spaces available");
        if (shelter.getStatus() == ShelterStatus.CLOSED) capacityLabel.setText("Shelter closed");
        occupancyLabel.setText(shelter.getOccupancy() + " checked in · Capacity " + shelter.getCapacity());
        updatedLabel.setText(shelter.getLastUpdated() == null ? "Update time unavailable"
                : "Reported " + shelter.getLastUpdated().format(DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a")));
        addressLabel.setText(shelter.hasAddress() ? shelter.getStreetAddress() + "\n"
                + shelter.getCity() + ", " + shelter.getState() + " " + shelter.getZipCode() : "Address unavailable");
        petLabel.setText(shelter.acceptsDogs() ? "Dogs allowed. Other pet policies are not recorded."
                : "Dogs not allowed. Other pet policies are not recorded.");
        medicalLabel.setText(shelter.hasMedicalStaff() ? "Medical staff on site" : "No medical staff reported");
        directionsButton.setDisable(!shelter.hasAddress());
        checkInButton.setDisable(!available);
    }

    @FXML
    private void directions() throws IOException {
        App.setRoot("shelter_directions");
    }
    @FXML private void checkIn() throws IOException {
        ShelterCheckInController.setReturnScreen("shelter_detail");
        App.setRoot("shelter_check_in");
    }
    private void notice(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML private void back() throws IOException { App.setRoot("shelter_list"); }
    @FXML private void openHome() throws IOException { App.setRoot(ResidentScreens.forRole("user_home")); }
    @FXML private void openRequests() throws IOException { App.setRoot(ResidentScreens.forRole("my_requests")); }
    @FXML private void openSafety() throws IOException { App.setRoot("safety"); }
    @FXML private void openAccount() throws IOException { App.setRoot(ResidentScreens.forRole("account")); }
}
