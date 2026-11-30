package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.TaskAssignment;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Alert;

/**
 * Small helpers shared by the volunteer screens.
 */
public final class VolunteerScreens {

    private VolunteerScreens() {
    }

    /** Opens a screen. */
    public static void go(String screen) {
        try {
            App.setRoot(screen);
        } catch (IOException exception) {
            showError("That screen could not be opened.");
        }
    }

    /** Remembers a request and opens a screen that shows it. */
    public static void open(String screen, AidRequest request) {
        RequestInfo.selected = request;
        go(screen);
    }

    /**
     * Sends the user to log in. Used when a screen is opened without a
     * logged-in volunteer; it runs after the current screen finishes loading.
     */
    public static void goToLogin() {
        Platform.runLater(() -> go("login"));
    }

    /**
     * Gets the request the previous screen picked. If there is none, or no volunteer
     * is logged in, the user is sent back to volunteer home (or login).
     *
     * @return the request, or null if the screen should not be shown
     */
    public static AidRequest selectedRequest() {
        if (ReliefApplication.getInstance().getCurrentVolunteer() == null) {
            goToLogin();
            return null;
        }
        if (RequestInfo.selected == null) {
            Platform.runLater(() -> go("volunteer_home"));
            return null;
        }
        return RequestInfo.selected;
    }

    /** The logged-in volunteer's task for the selected request, or null. */
    public static TaskAssignment selectedTask() {
        return ReliefApplication.getInstance().getMyTask(RequestInfo.selected);
    }

    /** Shows or hides a part of the screen, and gives its space back when hidden. */
    public static void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    /** Shows an error message in a popup. */
    public static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Something went wrong");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
