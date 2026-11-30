package com.controllers;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import com.model.HurricaneDirectory;
import com.model.User;
import javafx.scene.control.Label;
import javafx.scene.text.Text;

/**
 * Fills the storm card on the resident and guest home screens from
 * json/hurricanedirectory.json.
 */
public final class StormInfo {

    private static final DateTimeFormatter UPDATED =
            DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a", Locale.US);

    private StormInfo() {
    }

    /**
     * Fills in the storm card. 
     *
     * @param user 
     */
    public static void fill(User user, Label warningTitle, Label warningText, Label nameLabel,
            Label categoryLabel, Label windLabel, Label movementLabel, Label updatedLabel,
            Text mapCityText, Text mapStormText) {
        HurricaneDirectory storm = HurricaneDirectory.getInstance();
        String name = storm.getName() == null || storm.getName().isEmpty()
                ? "Active storm" : "Hurricane " + storm.getName();
        String category = storm.getHurricaneCategory() == null ? ""
                : "CATEGORY " + storm.getHurricaneCategory().name().replace("CATEGORY_", "");
        String city = ResidentScreens.cityOf(user);
        String town = city.contains(",") ? city.substring(0, city.indexOf(',')) : city;

        set(nameLabel, name);
        set(categoryLabel, category);
        set(windLabel, storm.getWindSpeed() + " mph winds");
        set(movementLabel, storm.getMovement());
        set(updatedLabel, storm.getUpdatedAt() == null ? ""
                : UPDATED.format(storm.getUpdatedAt()).toUpperCase(Locale.US));
        if (mapCityText != null) {
            mapCityText.setText(town.isEmpty() ? "You" : town);
        }
        if (mapStormText != null) {
            mapStormText.setText((storm.getName() == null ? "STORM" : storm.getName().toUpperCase(Locale.US))
                    + " · " + category.replace("CATEGORY ", "CAT "));
        }

        // Residents see whether their own ZIP code is in the warning area
        String zip = zipOf(user);
        if (zip.isEmpty()) {
            set(warningTitle, "Hurricane warning");
            set(warningText, "Hurricane conditions are expected in the warning area. "
                    + "Follow local evacuation orders, not the map alone.");
        } else if (storm.isAffected(zip)) {
            set(warningTitle, "Hurricane warning · " + town);
            set(warningText, "Your ZIP code " + zip + " is in the warning area. Hurricane conditions are "
                    + "expected. Follow local evacuation orders, not the map alone.");
        } else {
            set(warningTitle, "Storm watch · " + town);
            set(warningText, "Your ZIP code " + zip + " is outside the current warning area. "
                    + "Keep checking for updates and follow local officials.");
        }
    }

    /** The ZIP code at the end of a user's home address */
    static String zipOf(User user) {
        if (user == null || user.getHomeAddress() == null) {
            return "";
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\b(\\d{5})\\b")
                .matcher(user.getHomeAddress());
        String zip = "";
        while (matcher.find()) {
            zip = matcher.group(1);
        }
        return zip;
    }

    private static void set(Label label, String text) {
        if (label != null) {
            label.setText(text);
        }
    }
}
