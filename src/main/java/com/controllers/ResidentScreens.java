package com.controllers;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import com.hurricane.App;
import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.TaskAssignment;
import com.model.TaskStatus;
import com.model.User;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;

/**
 * Small helpers shared by the resident request and household screens.
 */
public final class ResidentScreens {

    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a", Locale.US);

    private ResidentScreens() {
    }

    /** Opens a screen. */
    public static void go(String screen) {
        try {
            App.setRoot(screen);
        } catch (IOException exception) {
            showMessage("Something went wrong", "That screen could not be opened.");
        }
    }

    /**
     * Screens shared by residents and volunteers use this
     * so their navigation buttons lead to the volunteer's own screens
     *
     * @param residentScreen screens that resident would go to
     * @return the matching volunteer screen, or the same screen for everyone else
     */
    public static String forRole(String residentScreen) {
        if (ReliefApplication.getInstance().getCurrentVolunteer() == null) {
            return residentScreen;
        }
        switch (residentScreen) {
            case "user_home": return "volunteer_home";
            case "my_requests": return "volunteer_tasks";
            case "account": return "volunteer_profile";
            default: return residentScreen;
        }
    }

    /** Sends the user to log in, after the current screen finishes loading. */
    public static void goToLogin() {
        Platform.runLater(() -> go("login"));
    }

    /**
     * Gets the request picked on My Requests. If nobody is logged in, or no request
     * was picked, the user is sent to login or back to My Requests.
     *
     * @return the request, or null if the screen should not be shown
     */
    public static AidRequest selectedRequest() {
        if (!ReliefApplication.getInstance().isLoggedIn()) {
            Platform.runLater(() -> go("login"));
            return null;
        }
        if (RequestInfo.selected == null) {
            Platform.runLater(() -> go("my_requests"));
            return null;
        }
        return RequestInfo.selected;
    }

    /** Opens the full request detail screen for a request. */
    public static void openDetail(Node anyNodeOnScreen, AidRequest request) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("request_detail.fxml"));
            Parent view = loader.load();
            AccountController.applyTextScale(view);
            RequestDetailController controller = loader.getController();
            anyNodeOnScreen.getScene().setRoot(view);
            controller.openRequest(request.getRequestId());
        } catch (IOException exception) {
            showMessage("Something went wrong", "The request details could not be opened.");
        }
    }

    /** The city and state from a user's home address, such as "Charleston, SC". */
    public static String cityOf(User user) {
        if (user == null || user.getHomeAddress() == null) {
            return "";
        }
        String[] parts = user.getHomeAddress().split(",");
        if (parts.length < 3) {
            return "";
        }
        String state = parts[2].trim().split("\\s+")[0];
        return parts[1].trim() + ", " + state;
    }

    /** The volunteer currently helping with a request, or null. */
    public static TaskAssignment activeTask(AidRequest request) {
        TaskAssignment active = null;
        for (TaskAssignment task : request.getAssignments()) {
            if (task.getStatus() != TaskStatus.CANCELLED) {
                active = task;
            }
        }
        return active;
    }

    /** A volunteer's first name, or "Your volunteer". */
    public static String volunteerName(TaskAssignment task) {
        if (task == null || task.getVolunteer() == null) {
            return "Your volunteer";
        }
        return RequestInfo.firstName(task.getVolunteer());
    }

    /** "Nov 30, 2026 · 10:15 AM", or "" when there is no time. */
    public static String when(LocalDateTime time) {
        return time == null ? "" : WHEN.format(time);
    }

    /** Shows a popup. */
    public static void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
