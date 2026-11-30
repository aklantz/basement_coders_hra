package com.controllers;

import java.io.IOException;
import com.hurricane.App;
import javafx.fxml.FXML;

/**
 * Controls the role selection screen (R19).
 */
public class ChooseRoleController {

    @FXML
    private void btnResidentClicked() throws IOException {
        App.setRoot("signup");
    }

    @FXML
    private void btnVolunteerClicked() throws IOException {
        App.setRoot("volunteer_signup");
    }
}
