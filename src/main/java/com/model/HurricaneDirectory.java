package com.model;

import java.util.ArrayList;

public class HurricaneDirectory {

    private static HurricaneDirectory hurricaneDirectory;
    private ArrayList<ZipCode> zipCodes;
    private int windSpeed;
    private HurricaneCategory category;
    private String name;
    private String movement;
    private String updatedAt;

    /**
     * Loads the hurricane from DataLoader
     */
    private HurricaneDirectory() {
        zipCodes = DataLoader.getAffectedZipCodes();
        windSpeed = DataLoader.getWindSpeed();
        category = DataLoader.getHurricaneCategory();
        name = DataLoader.getHurricaneText("name");
        movement = DataLoader.getHurricaneText("movement");
        updatedAt = DataLoader.getHurricaneText("updatedAt");
    }

    /**
     * Singleton
     */
    public static HurricaneDirectory getInstance() {
        if (hurricaneDirectory == null) {
            hurricaneDirectory = new HurricaneDirectory();
        }
        return hurricaneDirectory;
    }

    public ArrayList<ZipCode> getAffectedZipCodes() {
        return zipCodes;
    }

    public HurricaneCategory getHurricaneCategory() {
        return category;
    }

    /**
     * @return the hurricane's wind speed in mph
     */
    public int getWindSpeed() {
        return windSpeed;
    }

    /**
     * @return the storm's name
     */
    public String getName() {
        return name;
    }

    /**
     * @return which way and how fast the storm is moving
     */
    public String getMovement() {
        return movement;
    }

    /**
     * @return when the storm information was last updated
     */
    public java.time.LocalDateTime getUpdatedAt() {
        try {
            return updatedAt.isEmpty() ? null : java.time.LocalDateTime.parse(updatedAt);
        } catch (java.time.format.DateTimeParseException exception) {
            return null;
        }
    }

    /**
     * @return the storm's latitude
     */
    public Double getLatitude() {
        return number(DataLoader.getHurricaneText("latitude"));
    }

    /**
     * @return the storm's longitude
     */
    public Double getLongitude() {
        return number(DataLoader.getHurricaneText("longitude"));
    }

    private static Double number(String text) {
        try {
            return text == null || text.isEmpty() ? null : Double.valueOf(text);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * Checks whether a ZIP code is inside the warning area
     *
     * @param zipCode the ZIP code
     * @return true if the ZIP code is affected by the storm
     */
    public boolean isAffected(String zipCode) {
        for (ZipCode affected : zipCodes) {
            if (affected.matches(zipCode)) {
                return true;
            }
        }
        return false;
    }
}