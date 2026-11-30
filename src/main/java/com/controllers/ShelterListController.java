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
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Displays shelters in the hurricane's affected ZIP codes. */
public class ShelterListController {
    @FXML private ToggleButton openFilter;
    @FXML private ToggleButton petsFilter;
    @FXML private ToggleButton medicalFilter;
    @FXML private Label countLabel;
    @FXML private Label locationLabel;
    @FXML private VBox shelterList;
    @FXML private StackPane mapContainer;

    private static UUID selectedShelterId;

    public static UUID getSelectedShelterId() {
        return selectedShelterId;
    }

    /** Picks which shelter the shelter detail screen shows */
    public static void selectShelter(UUID shelterId) {
        selectedShelterId = shelterId;
    }

    @FXML private void initialize() {
        User user = ReliefApplication.getInstance().getCurrentUser();
        // Interactive map of the shelters (drag, zoom, click a pin)
        ShelterMap.installIn(mapContainer, user, 11);
        locationLabel.setText(user == null || user.getHomeAddress() == null
                ? "Location not set" : user.getHomeAddress());
        locationLabel.setWrapText(true);
        locationLabel.setMaxWidth(115);
        updateFilters();
    }

    @FXML private void updateFilters() {
        for (ToggleButton filter : new ToggleButton[]{openFilter, petsFilter, medicalFilter}) {
            filter.setStyle(filter.isSelected()
                    ? "-fx-background-color: #e1f1ee; -fx-cursor: hand;"
                    : "-fx-background-color: #e6ecf1; -fx-text-fill: #536879; -fx-cursor: hand;");
        }
        shelterList.getChildren().clear();
        int count = 0;
        for (Shelter shelter : ReliefApplication.getInstance().getShelterDirectory()) {
            if (shelter == null) continue;
            if (openFilter.isSelected() && shelter.getStatus() != ShelterStatus.OPEN) continue;
            if (petsFilter.isSelected() && !shelter.acceptsDogs()) continue;
            if (medicalFilter.isSelected() && !shelter.hasMedicalStaff()) continue;
            shelterList.getChildren().add(createShelterCard(shelter));
            count++;
        }
        countLabel.setText(count + (count == 1 ? " shelter" : " shelters"));
        if (count == 0) {
            shelterList.getChildren().add(label("No shelters match your filters in the affected area.", "subtitle"));
        }
    }

    private VBox createShelterCard(Shelter shelter) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setStyle("-fx-padding: 16;");
        card.setMinHeight(Region.USE_PREF_SIZE);
        Label status = label(shelter.getStatus() + " · " + shelter.getRemainingCapacity()
                + " of " + shelter.getCapacity() + " spaces available", "tag");
        if (shelter.getStatus() != ShelterStatus.OPEN) {
            status.setStyle("-fx-background-color: #fff0d5; -fx-text-fill: #94600d;");
        }
        String address = shelter.hasAddress() ? shelter.getStreetAddress() + ", "
                + shelter.getCity() + ", " + shelter.getState() + " " + shelter.getZipCode()
                : "Address unavailable";
        String facilities = (shelter.acceptsDogs() ? "Dogs allowed" : "Dogs not allowed")
                + " · " + (shelter.hasMedicalStaff() ? "Medical staff on site" : "No medical staff");
        String updated = shelter.getLastUpdated() == null ? "Update time unavailable"
                : "Updated " + shelter.getLastUpdated().format(DateTimeFormatter.ofPattern("MMM d, h:mm a"));
        Button view = new Button("View shelter");
        view.getStyleClass().add("secondary-button");
        view.setMaxWidth(Double.MAX_VALUE);
        view.setOnAction(event -> viewShelter(shelter));
        card.getChildren().addAll(label(shelter.getName(), "card-title"), status,
                label(address, "subtitle"), label(facilities, "subtitle"), label(updated, "hint"), view);
        return card;
    }

    private Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    private void viewShelter(Shelter shelter) {
        selectedShelterId = shelter.getResourceId();

        try {
            App.setRoot("shelter_detail");
        } catch (IOException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Unable to open shelter details.");
            alert.showAndWait();
    }
}

    @FXML private void openHome() throws IOException { App.setRoot(ResidentScreens.forRole("user_home")); }
    @FXML private void openRequests() throws IOException { App.setRoot(ResidentScreens.forRole("my_requests")); }
    @FXML private void openSafety() throws IOException { App.setRoot("safety"); }
    @FXML private void openAccount() throws IOException { App.setRoot(ResidentScreens.forRole("account")); }
}
