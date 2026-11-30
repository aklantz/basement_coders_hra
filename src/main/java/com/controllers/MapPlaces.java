package com.controllers;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.location.Address;
import com.location.Coordinates;
import com.location.MapTools;
import com.model.User;

/**
 * Finds where users and addresses are on the map, using the map API key.
 * Residents save a street address; volunteers save the ZIP codes they serve
 * (such as "29402, 29401"), so for them the first ZIP code is used.
 * Results are remembered so each place is only looked up once.
 * These calls use the network, so run them off the JavaFX thread.
 */
public final class MapPlaces {

    private static final Pattern ZIP = Pattern.compile("\\b(\\d{5})\\b");
    private static final Map<String, Coordinates> FOUND = new HashMap<>();

    private MapPlaces() {
    }

    /**
     * Where a user is: their street address, or their first service ZIP code.
     *
     * @return the coordinates, or null if they can't be found
     */
    public static Coordinates of(User user) {
        return user == null ? null : of(user.getHomeAddress());
    }

    /**
     * Where an address is. A full address ("112 Coming St, Charleston, SC 29403")
     * is looked up as a street address; a list of ZIP codes uses the first one.
     *
     * @return the coordinates, or null if it can't be found
     */
    public static Coordinates of(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String key = text.trim();
        synchronized (FOUND) {
            if (FOUND.containsKey(key)) {
                return FOUND.get(key);
            }
        }
        Coordinates found = null;
        try {
            Address address = streetAddress(key);
            if (address != null) {
                found = MapTools.getInstance().getCoordinates(address);
            } else if (firstZip(key) != null) {
                found = MapTools.getInstance().getCoordinatesForZip(firstZip(key));
            }
        } catch (Exception exception) {
            found = null;
        }
        if (found != null) {
            synchronized (FOUND) {
                FOUND.put(key, found);
            }
        }
        return found;
    }

    /** Reads "street, city, ST ZIP" into an Address, or null if it isn't one. */
    static Address streetAddress(String text) {
        String[] parts = text.split(",");
        if (parts.length != 3) {
            return null;
        }
        String[] stateAndZip = parts[2].trim().split("\\s+");
        if (parts[0].trim().isEmpty() || parts[1].trim().isEmpty() || stateAndZip.length != 2
                || parts[0].trim().matches("\\d{5}")) {
            return null;
        }
        return new Address(parts[0].trim(), parts[1].trim(), stateAndZip[0], stateAndZip[1]);
    }

    /** The first 5-digit ZIP code in the text, or null. */
    static String firstZip(String text) {
        Matcher matcher = ZIP.matcher(text);
        return matcher.find() ? matcher.group(1) : null;
    }
}
