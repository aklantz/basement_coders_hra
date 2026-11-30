package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Controls the expired request screen. */
public class RequestExpiredController {
    @FXML private Label locationLabel;
    @FXML private Label referenceLabel;
    @FXML private Label expirationDateLabel;
    @FXML private Label expirationMessageLabel;
    @FXML private Label needsLabel;
    @FXML private Label householdLabel;
    @FXML private Label handoffLabel;

    @FXML
    private void resubmit() throws IOException {
        // Open the request form for review; do not submit automatically.
        App.setRoot("request_relief");
    }

    @FXML private void back() throws IOException { App.setRoot("my_requests"); }
    @FXML private void openHome() throws IOException { App.setRoot("user_home"); }
    @FXML private void openRequests() throws IOException { App.setRoot("my_requests"); }
    @FXML private void openSafety() throws IOException { App.setRoot("safety"); }
    @FXML private void openAccount() throws IOException { App.setRoot("account"); }
}
