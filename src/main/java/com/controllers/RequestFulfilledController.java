package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Controls the fulfilled request screen. */
public class RequestFulfilledController {
    @FXML private Label locationLabel;
    @FXML private Label referenceLabel;
    @FXML private Label receiptDateLabel;
    @FXML private Label receiptMessageLabel;
    @FXML private Label needsLabel;
    @FXML private Label householdLabel;
    @FXML private Label handoffLabel;

    @FXML
    private void createAnother() throws IOException {
        App.setRoot("request_relief");
    }

    @FXML private void back() throws IOException { App.setRoot("my_requests"); }
    @FXML private void openHome() throws IOException { App.setRoot("user_home"); }
    @FXML private void openRequests() throws IOException { App.setRoot("my_requests"); }
    @FXML private void openSafety() throws IOException { App.setRoot("safety"); }
    @FXML private void openAccount() throws IOException { App.setRoot("account"); }
}
