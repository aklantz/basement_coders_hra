package com.controllers;

import com.hurricane.App;
import com.location.Address;
import com.location.Coordinates;
import com.location.MapTools;
import com.model.ReliefApplication;
import com.model.Shelter;
import com.model.ShelterStatus;
import com.model.User;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.UUID;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

/** Loads and exports driving directions to the selected shelter. */
public class ShelterDirectionsController {
    @FXML private Label locationLabel, shelterLabel, timeLabel, destinationLabel;
    @FXML private VBox stepsBox;
    @FXML private Button exportButton, checkInButton;
    private Shelter shelter;
    private Address origin, destination;
    private Task<Route> routeTask;
    private Route route;

    private static class Route {
        final long minutes;
        final String[] steps;
        Route(long minutes, String[] steps) {
            this.minutes = minutes;
            this.steps = steps;
        }
    }

    @FXML private void initialize() {
        ReliefApplication app = ReliefApplication.getInstance();
        User user = app.getCurrentUser();
        UUID id = ShelterListController.getSelectedShelterId();
        for (Shelter item : app.getAllShelters()) {
            if (item != null && id != null && id.equals(item.getResourceId())) {
                shelter = item;
                break;
            }
        }
        origin = user == null ? null : user.getAddress();
        locationLabel.setText(origin == null ? "Location not set" : origin.getCity() + ", " + origin.getState());
        if (shelter == null) {
            checkInButton.setDisable(true);
            unavailable("Return to the shelter list and select a shelter.");
            return;
        }
        shelterLabel.setText(shelter.getName());
        destination = shelter.getAddress();
        destinationLabel.setText(destination == null ? "Destination unavailable" : "To " + destination);
        checkInButton.setDisable(user == null || shelter.getStatus() != ShelterStatus.OPEN || shelter.getRemainingCapacity() <= 0);
        if (origin == null || destination == null) {
            unavailable("A saved home address and shelter address are required.");
            return;
        }
        routeTask = new Task<Route>() {
            @Override protected Route call() throws Exception {
                MapTools maps = MapTools.getInstance();
                Coordinates start = maps.getCoordinates(origin);
                Coordinates end = maps.getCoordinates(destination);
                String[] steps = maps.getDrivingDirections(start, end);
                double seconds = maps.getDrivingTime(start, end);
                if (steps == null || steps.length == 0 || !Double.isFinite(seconds) || seconds < 0) {
                    throw new IOException("Route unavailable");
                }
                return new Route(Math.round(seconds / 60.0), steps);
            }
        };
        routeTask.setOnSucceeded(event -> {
            route = routeTask.getValue();
            timeLabel.setText(route.minutes + " min drive");
            stepsBox.getChildren().clear();
            for (int i = 0; i < route.steps.length; i++) {
                addStep((i + 1) + "  " + route.steps[i]);
            }
            exportButton.setDisable(false);
        });
        routeTask.setOnFailed(event -> unavailable(System.getenv("MAP_API_KEY") == null || System.getenv("MAP_API_KEY").isBlank()
                ? "Mapping is not configured. Set MAP_API_KEY and restart the application."
                : "Unable to retrieve directions. Check your addresses and network connection, then reopen this screen."));
        Thread worker = new Thread(routeTask, "shelter-directions");
        worker.setDaemon(true);
        worker.start();
    }

    private void addStep(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("subtitle");
        label.setWrapText(true);
        label.setMinHeight(Label.USE_PREF_SIZE);
        stepsBox.getChildren().add(label);
    }

    private void unavailable(String message) {
        timeLabel.setText("Directions unavailable");
        stepsBox.getChildren().clear();
        addStep(message);
        exportButton.setDisable(true);
    }

    @FXML private void exportTrip() {
        if (route == null) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export shelter trip");
        chooser.setInitialFileName("shelter-trip.txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text files", "*.txt"));
        File file = chooser.showSaveDialog(exportButton.getScene().getWindow());
        if (file == null) return;
        StringBuilder text = new StringBuilder("Shelter directions\n" + shelter.getName() + "\nFrom: " + origin + "\nTo: " + destination + "\nEstimated drive: " + route.minutes + " min\n\n");
        for (int i = 0; i < route.steps.length; i++) text.append(i + 1).append(". ").append(route.steps[i]).append('\n');
        text.append("\nFollow official road closures. Never drive through floodwater. Travel time is an estimate.\n");
        try {
            Files.writeString(file.toPath(), text.toString(), StandardCharsets.UTF_8);
        } catch (IOException | SecurityException exception) {
            new Alert(Alert.AlertType.ERROR, "Unable to export trip.").showAndWait();
        }
    }

    @FXML private void checkIn() {
        new Alert(Alert.AlertType.INFORMATION, "Resident check-in is not yet available. Confirm arrival with shelter staff.").showAndWait();
    }

    @FXML private void back() throws IOException {
        if (routeTask != null) routeTask.cancel();
        App.setRoot("shelter_detail");
    }
}
