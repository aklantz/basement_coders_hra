package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

/**
 * Controls the guest home screen and sign-in prompt (R17).
 */
public class GuestHomeController {

    @FXML
    private ScrollPane guestContent;

    @FXML
    private StackPane signInOverlay;

    @FXML
    private Button loginButton;

    @FXML private Label locationLabel;
    @FXML private Label stormNameLabel;
    @FXML private Label categoryLabel;
    @FXML private Label windLabel;
    @FXML private Label movementLabel;
    @FXML private Label updatedLabel;
    @FXML private Text mapCityText;
    @FXML private Text mapStormText;

    @FXML
    private void initialize() {
        // Guests have no saved location, so only the storm details are shown
        locationLabel.setText("");
        StormInfo.fill(null, null, null, stormNameLabel, categoryLabel, windLabel,
                movementLabel, updatedLabel, mapCityText, mapStormText);
    }

    @FXML
    private void btnRequestReliefClicked() {
        guestContent.setDisable(true);
        guestContent.setOpacity(1);
        signInOverlay.setManaged(true);
        signInOverlay.setVisible(true);
        loginButton.requestFocus();
    }

    @FXML
    private void btnNotNowClicked() {
        signInOverlay.setVisible(false);
        signInOverlay.setManaged(false);
        guestContent.setDisable(false);
    }

    @FXML
    private void btnLoginClicked() throws IOException {
        App.setRoot("login");
    }

    @FXML
    private void btnCreateAccountClicked() throws IOException {
        App.setRoot("choose_role");
    }
}
