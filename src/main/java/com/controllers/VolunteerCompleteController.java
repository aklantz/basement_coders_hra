package com.controllers;

import java.io.File;
import java.util.ArrayList;
import com.model.AidRequest;
import com.model.ReliefApplication;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

/**
 * Volunteer checks off what they delivered,
 * adds a note and an optional photo, and submits the delivery
 */
public class VolunteerCompleteController {

    @FXML private Label referenceLabel;
    @FXML private VBox itemList;
    @FXML private TextArea noteArea;
    @FXML private Button photoButton;
    @FXML private VBox errorBox;
    @FXML private Label lbl_error;

    private final ArrayList<ToggleButton> itemButtons = new ArrayList<>();
    private AidRequest request;
    private File photo;

    @FXML
    private void initialize() {
        request = VolunteerScreens.selectedRequest();
        if (request == null) {
            return;
        }
        referenceLabel.setText(RequestInfo.reference(request) + " · " + RequestInfo.householdName(request));

        // One checkbox-style button per item the household asked for
        for (String item : RequestInfo.needs(request).split("\\s*[·,]\\s*")) {
            if (!item.isEmpty()) {
                addItem(item, request.getHouseholdSize() + " people");
            }
        }
    }
    

    private void addItem(String item, String detail) {
        Label name = new Label(item);
        name.getStyleClass().add("field-label");
        Label info = new Label(detail);
        info.getStyleClass().add("hint");

        ToggleButton button = new ToggleButton(item);
        button.setGraphic(new VBox(4, name, info));
        button.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
        button.getStyleClass().add("skill-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setSelected(true);

        Label check = new Label("✓");
        check.getStyleClass().add("skill-check");
        check.setMouseTransparent(true);
        check.visibleProperty().bind(button.selectedProperty());
        StackPane.setAlignment(check, Pos.CENTER_RIGHT);
        StackPane.setMargin(check, new Insets(0, 16, 0, 0));

        itemList.getChildren().add(new StackPane(button, check));
        itemButtons.add(button);
    }

    @FXML
    private void btnAddPhotoClicked() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a delivery photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File chosen = chooser.showOpenDialog(photoButton.getScene().getWindow());
        if (chosen != null) {
            photo = chosen;
            photoButton.setText("Photo added · " + chosen.getName());
        }
    }

    @FXML
    private void btnSubmitClicked() {
        ArrayList<String> delivered = new ArrayList<>();
        for (ToggleButton button : itemButtons) {
            if (button.isSelected()) {
                delivered.add(button.getText());
            }
        }
        if (delivered.isEmpty()) {
            lbl_error.setText("Select at least one delivered item.");
            VolunteerScreens.show(errorBox, true);
            return;
        }

        String note = "Delivered: " + String.join(", ", delivered) + "\n"
                + noteArea.getText().trim() + "\n"
                + "Photo: " + (photo == null ? "not added" : photo.getName());
        if (!ReliefApplication.getInstance().submitDelivery(request.getRequestId(), note)) {
            lbl_error.setText("The delivery could not be saved. Please try again.");
            VolunteerScreens.show(errorBox, true);
            return;
        }
        VolunteerScreens.open("volunteer_submitted", request);
    }

    @FXML
    private void back() {
        VolunteerScreens.open("volunteer_directions", request);
    }
}
