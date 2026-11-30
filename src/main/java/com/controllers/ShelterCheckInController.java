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

/** R31 Shelter check-in: the resident checks household members in when they arrive. */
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
        // Members already checked in here can't be checked in again
        Shelter housedAt = ReliefApplication.getInstance().findShelterHousing(member.getName(), member.isPet());
        boolean alreadyHere = housedAt != null;
        choice.setSelected(!alreadyHere);
        choice.setDisable(alreadyHere);
        String detail = member.isPet() ? "Pet · " + member.getPetType()
                : member.getAge() > 0 ? "Age " + member.getAge() : "Age not recorded";
        if (member.getMedicalNote() != null && !member.getMedicalNote().isBlank())
            detail += " · " + member.getMedicalNote();
        if (alreadyHere) detail = "Checked in at " + housedAt.getName() + " · " + detail;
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
        if (selections.isEmpty()) error = "No household members recorded. Add members in Account → Manage your household first.";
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

    @FXML private void confirm() throws IOException {
        refresh();
        if (confirmButton.isDisabled()) return;
        ArrayList<String> people = selected(false), pets = selected(true);
        if (!ReliefApplication.getInstance().checkInMyHouseholdToShelter(shelter.getResourceId(), people, pets)) {
            messageLabel.setText("Check-in could not be saved. The shelter may be full, or someone is already checked in.");
            confirmButton.setDisable(true);
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Checked in");
        alert.setHeaderText("You’re checked in at " + shelter.getName());
        alert.setContentText("People: " + String.join(", ", people)
                + "\nPets: " + (pets.isEmpty() ? "None" : String.join(", ", pets))
                + "\n\nShow this to shelter staff so they can verify your arrival.");
        alert.showAndWait();
        App.setRoot(returnScreen);
    }

    @FXML private void back() throws IOException { App.setRoot(returnScreen); }
}
