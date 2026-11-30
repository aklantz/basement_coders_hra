package com.controllers;

import com.hurricane.App;
import com.model.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Prepares a resident arrival summary for verification by shelter staff. */
public class ShelterCheckInController {
    @FXML private Label subtitleLabel, capacityLabel, summaryLabel, messageLabel;
    @FXML private VBox membersBox;
    @FXML private Button confirmButton;
    private final Map<CheckBox, HouseholdMember> selections = new LinkedHashMap<>();
    private Shelter shelter;
    private static String returnScreen = "shelter_detail";

    public static void setReturnScreen(String screen) {
        returnScreen = "shelter_directions".equals(screen) ? screen : "shelter_detail";
    }

    @FXML private void initialize() {
        ReliefApplication app = ReliefApplication.getInstance();
        UUID id = ShelterListController.getSelectedShelterId();
        for (Shelter item : app.getAllShelters()) {
            if (item != null && id != null && id.equals(item.getResourceId())) {
                shelter = item;
                break;
            }
        }
        if (shelter == null || app.getCurrentUser() == null) {
            messageLabel.setText("Select a shelter and sign in first.");
            return;
        }
        subtitleLabel.setText("Select members checking in at " + shelter.getName() + ".");
        for (Household household : app.getHouseholds()) {
            Label heading = new Label(household.getHouseholdName());
            heading.getStyleClass().add("card-title");
            membersBox.getChildren().add(heading);
            for (HouseholdMember member : household.getMembers()) addMember(member);
        }
        refresh();
    }

    private void addMember(HouseholdMember member) {
        CheckBox choice = new CheckBox(member.getName());
        choice.setWrapText(true);
        choice.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #142D45;");
        choice.setSelected(true);
        String detail = member.isPet() ? "Pet · " + member.getPetType()
                : member.getAge() > 0 ? "Age " + member.getAge() : "Age not recorded";
        if (member.getMedicalNote() != null && !member.getMedicalNote().isBlank())
            detail += " · " + member.getMedicalNote();
        Label description = new Label(detail);
        description.getStyleClass().add("subtitle");
        description.setWrapText(true);
        VBox card = new VBox(8, choice, description);
        card.getStyleClass().add("card");
        membersBox.getChildren().add(card);
        selections.put(choice, member);
        choice.selectedProperty().addListener((obs, oldValue, newValue) -> refresh());
    }

    private ArrayList<String> selected(boolean pets) {
        ArrayList<String> names = new ArrayList<>();
        selections.forEach((box, member) -> {
            if (box.isSelected() && member.isPet() == pets) names.add(member.getName());
        });
        return names;
    }

    private void refresh() {
        if (shelter == null) return;
        int people = selected(false).size(), pets = selected(true).size();
        capacityLabel.setText(shelter.getName().toUpperCase(java.util.Locale.ROOT) + " · " + shelter.getRemainingCapacity() + " SPACES AVAILABLE");
        summaryLabel.setText("Arriving together: " + people + (people == 1 ? " person" : " people") + " and " + pets + (pets == 1 ? " pet" : " pets"));
        String error = "";
        if (selections.isEmpty()) error = "No household members recorded. Add members in Account first.";
        else if (shelter.getStatus() != ShelterStatus.OPEN) error = "Shelter is not currently open for arrivals.";
        else if (people == 0) error = "Select at least one person.";
        else if (people > shelter.getRemainingCapacity()) error = "Not enough reported spaces for this group.";
        else if (pets > 0) {
            for (Map.Entry<CheckBox, HouseholdMember> entry : selections.entrySet()) {
                HouseholdMember member = entry.getValue();
                if (entry.getKey().isSelected() && member.isPet() && (!"dog".equalsIgnoreCase(member.getPetType()) || !shelter.acceptsDogs())) {
                    error = "Pet accommodation is not confirmed. Ask shelter staff before arrival.";
                    break;
                }
            }
        }
        messageLabel.setText(error);
        confirmButton.setDisable(!error.isEmpty());
    }

    @FXML private void confirm() {
        refresh();
        if (confirmButton.isDisabled()) return;
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Arrival summary");
        alert.setHeaderText("Show this summary to shelter staff");
        alert.setContentText(shelter.getName() + "\nPeople: " + String.join(", ", selected(false))
                + "\nPets: " + (selected(true).isEmpty() ? "None" : String.join(", ", selected(true)))
                + "\n\nNot checked in yet. Staff must verify arrival and register occupants.");
        alert.showAndWait();
    }

    @FXML private void back() throws IOException { App.setRoot(returnScreen); }
}
