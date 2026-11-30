package com.controllers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import com.hurricane.App;
import com.model.ReliefApplication;
import com.model.Shelter;
import com.model.ShelterStatus;
import com.model.User;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

/**
 * Controls safety guidance, offline checklist saving,
 * shelter contact information and navigation.
 */
public class SafetyController {

    
    private static final String REQUESTS_SCREEN = "my_requests";
    private static final String ACCOUNT_SCREEN = "account";

    private static final String CHECKLIST =
            "HURRICANE SAFETY CHECKLIST\n\n"
            + "1. Follow evacuation orders early. "
            + "Plan an accessible route and bring medication.\n\n"
            + "2. Never walk or drive through floodwater.\n\n"
            + "3. Keep generators outdoors, at least 20 ft "
            + "from doors and windows.\n\n"
            + "4. Stay inside until local officials say it's safe.\n\n"
            + "For immediate emergency assistance in the US, "
            + "call 911 from a phone. This app does not dispatch rescue.\n\n"
            + "This file does not contain live storm alerts, "
            + "road conditions or shelter availability.\n\n"
            + "Sources:\n"
            + "https://www.ready.gov/hurricanes\n"
            + "https://www.noaa.gov/use-caution-after-storms\n"
            + "https://www.911.gov/calling-911/\n";

    private final Path checklistFile = Path.of(
            System.getProperty("user.home"),
            "HurricaneTracker",
            "safety-checklist.txt"
    );

    private Node previousFocus;

    @FXML
    private StackPane safetyRoot;

    @FXML
    private BorderPane mainContent;

    @FXML private Label locationLabel;
    @FXML private Label shelterNameLabel;
    @FXML private Label shelterStatusLabel;
    @FXML private Label shelterSpaceLabel;
    @FXML private Label shelterAddressLabel;
    @FXML private Label shelterMedicalLabel;
    @FXML private Label shelterPetsLabel;
    @FXML private Label shelterUpdatedLabel;
    @FXML private Button shelterButton;

    /** The shelter shown in the "Nearby shelters" card. */
    private Shelter nearbyShelter;

    @FXML
    private Label offlineTitleLabel;

    @FXML
    private Label offlineDescriptionLabel;

    @FXML
    private StackPane informationOverlay;

    @FXML
    private Label informationTitleLabel;

    @FXML
    private Label informationMessageLabel;

    @FXML
    private Button informationDoneButton;

    @FXML
    private void initialize() {
        if (Files.isRegularFile(checklistFile)) {
            showSavedChecklistStatus();
        }
        User user = ReliefApplication.getInstance().getCurrentUser();
        locationLabel.setText(ResidentScreens.cityOf(user));
        showNearbyShelter(StormInfo.zipOf(user));
    }

    /**
     * Shows an open shelter in the user's ZIP code, or the open shelter with
     * the most space if none is in their ZIP code
     */
    private void showNearbyShelter(String zip) {
        for (Shelter shelter : ReliefApplication.getInstance().getShelterDirectory()) {
            if (shelter == null || shelter.getStatus() != ShelterStatus.OPEN) {
                continue;
            }
            boolean inMyZip = !zip.isEmpty() && zip.equals(shelter.getZipCode());
            if (nearbyShelter == null || inMyZip
                    || (!zip.equals(nearbyShelter.getZipCode())
                    && shelter.getRemainingCapacity() > nearbyShelter.getRemainingCapacity())) {
                nearbyShelter = shelter;
                if (inMyZip) {
                    break;
                }
            }
        }
        if (nearbyShelter == null) {
            shelterNameLabel.setText("No open shelters right now");
            shelterStatusLabel.setText("CHECK BACK SOON");
            shelterSpaceLabel.setText("");
            shelterAddressLabel.setText("Follow local officials for shelter openings.");
            shelterMedicalLabel.setText("");
            shelterPetsLabel.setText("");
            shelterUpdatedLabel.setText("");
            shelterButton.setText("View all shelters");
            return;
        }
        Shelter shelter = nearbyShelter;
        shelterNameLabel.setText(shelter.getName());
        shelterStatusLabel.setText(shelter.getRemainingCapacity() > 0 ? "Space reported" : "Full");
        shelterSpaceLabel.setText(shelter.getRemainingCapacity() + " of " + shelter.getCapacity() + " spaces");
        shelterAddressLabel.setText(shelter.hasAddress() ? shelter.getStreetAddress() + ", "
                + shelter.getCity() + ", " + shelter.getState() + " " + shelter.getZipCode()
                : "Address unavailable");
        shelterMedicalLabel.setText(shelter.hasMedicalStaff() ? "Medical staff on site" : "No medical staff on site");
        shelterPetsLabel.setText(shelter.acceptsDogs() ? "Dogs accepted" : "Dogs not accepted");
        shelterUpdatedLabel.setText(shelter.getLastUpdated() == null ? ""
                : "Reported " + shelter.getLastUpdated().format(
                        java.time.format.DateTimeFormatter.ofPattern("MMM d · h:mm a")));
    }

    @FXML
    private void showEmergencyInstructions() {
        showInformation(
                "Emergency assistance",
                "For immediate police, fire or medical help "
                + "in the US, call 911 from a phone.\n\n"
                + "This desktop app does not place the call "
                + "or dispatch emergency services."
        );
    }

    @FXML
    private void saveChecklist() {
        try {
            Files.createDirectories(checklistFile.getParent());

            Files.writeString(
                    checklistFile,
                    CHECKLIST,
                    StandardCharsets.UTF_8
            );

            showSavedChecklistStatus();

            showInformation(
                    "Checklist saved",
                    "Your safety checklist is available offline at:\n\n"
                    + checklistFile
            );

        } catch (IOException | SecurityException exception) {
            showInformation(
                    "Unable to save checklist",
                    "The checklist could not be saved to this device. "
                    + "Check that your application has permission "
                    + "to write to your user folder."
            );
        }
    }

    private void showSavedChecklistStatus() {
        offlineTitleLabel.setText("Offline safety pack saved");

        String savedAt = "";
        try {
            savedAt = " " + java.time.LocalDateTime.ofInstant(
                    Files.getLastModifiedTime(checklistFile).toInstant(),
                    java.time.ZoneId.systemDefault())
                    .format(java.time.format.DateTimeFormatter.ofPattern("MMM d 'at' h:mm a"));
        } catch (IOException exception) {
            savedAt = "";
        }
        offlineDescriptionLabel.setText(
                "Checklist saved" + savedAt + ". Maps, shelter "
                + "space and storm alerts still need "
                + "current information."
        );
    }

    @FXML
    private void showShelterContact() throws IOException {
        // Opens the real shelter's detail page (shelters have no phone number on file)
        if (nearbyShelter == null) {
            App.setRoot("shelter_list");
            return;
        }
        ShelterListController.selectShelter(nearbyShelter.getResourceId());
        App.setRoot("shelter_detail");
    }

    @FXML
    private void openHome() throws IOException {
        App.setRoot("user_home");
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

    private boolean isGuest() {
        return ReliefApplication.getInstance()
                .getCurrentUser() == null;
    }

    private void openScreen(String filename) throws IOException {
        if (App.class.getResource(filename + ".fxml") == null) {
            showInformation(
                    "Screen unavailable",
                    "Cannot find " + filename + ".fxml. "
                    + "Check the destination filename "
                    + "in SafetyController."
            );
            return;
        }

        App.setRoot(filename);
    }

    private void showInformation(String title, String message) {
        if (safetyRoot.getScene() != null) {
            previousFocus = safetyRoot.getScene().getFocusOwner();
        }

        informationTitleLabel.setText(title);
        informationMessageLabel.setText(message);

        mainContent.setDisable(true);

        informationOverlay.setManaged(true);
        informationOverlay.setVisible(true);
        informationOverlay.toFront();

        informationDoneButton.requestFocus();
    }

    @FXML
    private void closeInformation() {
        informationOverlay.setVisible(false);
        informationOverlay.setManaged(false);

        mainContent.setDisable(false);

        if (previousFocus != null && !previousFocus.isDisabled()) {
            previousFocus.requestFocus();
        } else {
            safetyRoot.requestFocus();
        }
    }

    @FXML
    private void handleOverlayKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            closeInformation();
            event.consume();
        }
    }

    @FXML
    private void openShelters() throws IOException {
        App.setRoot("shelter_list");
    }
}