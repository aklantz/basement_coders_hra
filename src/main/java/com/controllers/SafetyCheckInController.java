package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

public class SafetyCheckInController {
    @FXML private ToggleGroup status0;
    @FXML private ToggleGroup status1;
    @FXML private ToggleGroup status2;
    @FXML private ToggleGroup status3;

    @FXML
    private void initialize() {
        for (ToggleGroup group : new ToggleGroup[]{status0, status1, status2, status3}) {
            group.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
                // Keep one status selected for each member.
                if (newValue == null && oldValue != null) {
                    group.selectToggle(oldValue);
                }
                updateColors(group);
            });
            updateColors(group);
        }
    }

    private void updateColors(ToggleGroup group) {
        for (Toggle toggle : group.getToggles()) {
            ToggleButton button = (ToggleButton) toggle;
            button.setStyle("-fx-background-color: " + (button.isSelected() ? "#087F7A" : "#E5F0F2")
                    + "; -fx-text-fill: " + (button.isSelected() ? "white" : "#142D45")
                    + "; -fx-background-radius: 8; -fx-font-size: 11px;"
                    + " -fx-font-weight: bold; -fx-padding: 9 10; -fx-cursor: hand;");
        }
    }

    @FXML
    private void saveCheckIn() throws IOException {
        // Backend persistence will be connected when household data is integrated.
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Safety check-in");
        alert.setHeaderText(null);
        alert.setContentText("Prototype only: safety selections have not been saved or sent to a coordinator.");
        alert.showAndWait();
        back();
    }

    @FXML
    private void back() throws IOException {
        App.setRoot("household");
    }
}
