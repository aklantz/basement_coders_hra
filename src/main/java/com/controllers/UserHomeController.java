package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import com.model.AidRequest;
import com.model.ReliefApplication;
import com.model.RequestStatus;
import com.model.ResidentRequests;
import com.model.User;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * Controls the resident home screen, navigation,
 * and the container for the functional map.
 */
public class UserHomeController {

    /*
     * EXAMPLE FILENAMES:
     * Replace these with your actual FXML filenames.
     * Do not include ".fxml".
     */
    private static final String REQUEST_RELIEF_SCREEN = "request_relief";
    private static final String REQUESTS_SCREEN = "my_requests";
    private static final String SHELTERS_SCREEN = "shelter_list";
    private static final String SAFETY_SCREEN = "safety";
    private static final String ACCOUNT_SCREEN = "account";

    @FXML
    private Label lbl_welcome;

    @FXML private Label locationLabel;
    @FXML private Label warningTitle;
    @FXML private Label warningText;
    @FXML private Label stormNameLabel;
    @FXML private Label categoryLabel;
    @FXML private Label windLabel;
    @FXML private Label movementLabel;
    @FXML private Label updatedLabel;
    @FXML private Button viewRequestsButton;

    @FXML
    private StackPane mapContainer;

    @FXML
    private Button findShelterButton;

    @FXML
    private Button safetyChecklistButton;

    @FXML
    private HBox shelterRow;

    @FXML
    private HBox safetyRow;

    @FXML
    private void initialize() {
        updateWelcomeMessage();

        // Storm card and location come from the hurricane file and the user's address
        User user = ReliefApplication.getInstance().getCurrentUser();
        locationLabel.setText(ResidentScreens.cityOf(user));
        StormInfo.fill(user, warningTitle, warningText, stormNameLabel, categoryLabel,
                windLabel, movementLabel, updatedLabel, null, null);

        // Interactive map: shelters, your location and the storm
        ShelterMap.installIn(mapContainer, user, 10);
        viewRequestsButton.setText("View my requests · " + activeRequests(user) + " active");

        // Keep each row's arrow aligned to the button's right edge.
        shelterRow.prefWidthProperty().bind(
                findShelterButton.widthProperty().subtract(2)
        );

        safetyRow.prefWidthProperty().bind(
                safetyChecklistButton.widthProperty().subtract(2)
        );

        /*
         * Initialize your map here once its source is available,
         * then pass its JavaFX view to installMap(...).
         */
    }

    private void updateWelcomeMessage() {
        User user = ReliefApplication.getInstance().getCurrentUser();

        if (user == null
                || user.getFullName() == null
                || user.getFullName().isBlank()) {
            lbl_welcome.setText("Welcome");
            return;
        }

        String firstName = user.getFullName()
                .trim()
                .split("\\s+")[0];

        lbl_welcome.setText(VolunteerHomeController.greeting() + ", " + firstName);
    }

    @FXML
    private void openRequestRelief() throws IOException {
        if (isGuest()) {
            App.setRoot("login");
            return;
        }

        openScreen(REQUEST_RELIEF_SCREEN);
    }

    @FXML
    private void openRequests() throws IOException {
        if (isGuest()) {
            App.setRoot("login");
            return;
        }

        openScreen(REQUESTS_SCREEN);
    }

    @FXML
    private void openAccount() throws IOException {
        if (isGuest()) {
            App.setRoot("login");
            return;
        }

        openScreen(ACCOUNT_SCREEN);
    }

    @FXML
    private void openShelters() throws IOException {
        openScreen(SHELTERS_SCREEN);
    }

    @FXML
    private void openSafety() throws IOException {
        openScreen(SAFETY_SCREEN);
    }

    /**
     * Opens a screen if its FXML resource exists.
     */
    private void openScreen(String filename) throws IOException {
        if (App.class.getResource(filename + ".fxml") == null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);

            alert.setTitle("Screen unavailable");
            alert.setHeaderText("This screen could not be opened");
            alert.setContentText(
                    "Cannot find " + filename + ".fxml.\n\n"
                    + "Check the destination filename in "
                    + "UserHomeController and make sure the file "
                    + "is in src/main/resources/com/hurricane/."
            );

            if (mapContainer.getScene() != null
                    && mapContainer.getScene().getWindow() != null) {
                alert.initOwner(
                        mapContainer.getScene().getWindow()
                );
            }

            alert.showAndWait();
            return;
        }

        App.setRoot(filename);
    }

    /** How many of the user's requests are still open */
    private int activeRequests(User user) {
        int active = 0;
        for (AidRequest request : ReliefApplication.getInstance().getRequests()) {
            if (ResidentRequests.belongsTo(request, user) && !ResidentRequests.isCancelled(request)
                    && (request.getStatus() == RequestStatus.SUBMITTED
                    || request.getStatus() == RequestStatus.ASSIGNED
                    || request.getStatus() == RequestStatus.IN_PROGRESS)) {
                active++;
            }
        }
        return active;
    }

    private boolean isGuest() {
        return ReliefApplication.getInstance().getCurrentUser() == null;
    }

    /**
     * Embeds an existing JavaFX map view.
     * Call this on the JavaFX Application Thread.
     *
     * @param mapView the map control or map FXML root
     */
    public void installMap(Node mapView) {
        if (mapView == null) {
            throw new IllegalArgumentException(
                    "The map view cannot be null."
            );
        }

        if (mapView.getParent() != null
                && mapView.getParent() != mapContainer) {
            throw new IllegalArgumentException(
                    "The map view is already attached "
                    + "to another layout."
            );
        }

        if (mapView instanceof Region) {
            Region region = (Region) mapView;

            region.setMinSize(0, 0);
            region.setMaxSize(
                    Double.MAX_VALUE,
                    Double.MAX_VALUE
            );
        }

        mapContainer.getChildren().setAll(mapView);
    }

    @FXML
    private void btnLogoutClicked() throws IOException {
        ReliefApplication.getInstance().logout();
        App.setRoot("splashscreen");
    }
}