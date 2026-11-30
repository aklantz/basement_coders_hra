package com.controllers;

import java.util.Optional;
import com.model.AidRequest;
import com.model.ReliefApplication;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

/**Nobody took the request within 72 hours. */
public class RequestExpiredController {
    @FXML private Label locationLabel;
    @FXML private Label referenceLabel;
    @FXML private Label expirationDateLabel;
    @FXML private Label expirationMessageLabel;
    @FXML private Label needsLabel;
    @FXML private Label householdLabel;
    @FXML private Label handoffLabel;

    private AidRequest request;

    @FXML
    private void initialize() {
        request = ResidentScreens.selectedRequest();
        if (request == null) {
            return;
        }
        locationLabel.setText(ResidentScreens.cityOf(ReliefApplication.getInstance().getCurrentUser()));
        referenceLabel.setText(RequestInfo.reference(request) + " · " + RequestInfo.needs(request));
        // Requests expire 72 hours after they are created
        expirationDateLabel.setText(request.getCreatedAt() == null ? "Expired"
                : "Expired " + ResidentScreens.when(request.getCreatedAt().plusHours(72)));
        expirationMessageLabel.setText("This request closed without an assignment or delivery. "
                + "If you still need help, review your details and resubmit.");
        needsLabel.setText(RequestInfo.needs(request));
        householdLabel.setText(RequestInfo.household(request));
        handoffLabel.setText(RequestInfo.accessNotes(request));
    }

    @FXML
    private void resubmit() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Send this request again with the same details? You can review and edit it next.",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Resubmit request");
        confirm.setHeaderText(null);
        Optional<ButtonType> answer = confirm.showAndWait();
        if (!answer.isPresent() || answer.get() != ButtonType.YES) {
            return;
        }
        AidRequest fresh = ReliefApplication.getInstance().resubmitMyRequest(request.getRequestId());
        if (fresh == null) {
            ResidentScreens.showMessage("Resubmit request",
                    "Your request could not be resubmitted. You may already have an open request.");
            return;
        }
        RequestInfo.selected = fresh;
        ResidentScreens.openDetail(referenceLabel, fresh);
    }

    @FXML private void back() { ResidentScreens.go("my_requests"); }
    @FXML private void openHome() { ResidentScreens.go("user_home"); }
    @FXML private void openRequests() { ResidentScreens.go("my_requests"); }
    @FXML private void openSafety() { ResidentScreens.go("safety"); }
    @FXML private void openAccount() { ResidentScreens.go("account"); }
}
