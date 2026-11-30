package com.controllers;

import java.util.Locale;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.model.AidRequest;
import com.model.RequestCategory;
import com.model.ResidentRequests;
import com.model.User;

/**
 * Remembers which request the user picked, so the next screen can show it,
 * and formats request details the same way on every screen.
 */
public final class RequestInfo {

    /** The request picked on the previous screen. */
    public static AidRequest selected;

    private static final Pattern ZIP = Pattern.compile("\\b(\\d{5})\\b");

    private RequestInfo() {
    }

    /** Short reference code, such as A1B2C3D4. */
    public static String reference(AidRequest request) {
        if (request == null || request.getRequestId() == null) {
            return "";
        }
        return request.getRequestId().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }

    /** Name of the kind of help, such as "Food" or "Transport". */
    public static String title(RequestCategory category) {
        if (category == null) {
            return "Relief request";
        }
        switch (category) {
            case FOOD: return "Food";
            case WATER: return "Water";
            case MEDICAL: return "Medical supplies";
            case RESCUE: return "Rescue support";
            case TRANSPORT: return "Transport";
            case SUPPLIES: return "Supplies";
            case POWER: return "Power & charging";
            case DEBRIS_REMOVAL: return "Debris removal";
            default: return "Other essentials";
        }
    }

    /** The ZIP code in the request's address, or "unknown". */
    public static String zip(AidRequest request) {
        String address = request == null ? null : request.getStreetAddress();
        if (address == null) {
            return "unknown";
        }
        String zip = "unknown";
        Matcher matcher = ZIP.matcher(address);
        while (matcher.find()) {
            zip = matcher.group(1);
        }
        return zip;
    }

    /** Street line of the address, such as "112 Coming St". */
    public static String street(AidRequest request) {
        String address = value(request == null ? null : request.getStreetAddress(), "Address not recorded");
        int comma = address.indexOf(',');
        return comma < 0 ? address : address.substring(0, comma).trim();
    }

    /** City, state and ZIP part of the address. */
    public static String city(AidRequest request) {
        String address = value(request == null ? null : request.getStreetAddress(), "");
        int comma = address.indexOf(',');
        return comma < 0 ? "" : address.substring(comma + 1).trim();
    }

    /** "3 people · 1 child · 1 adult 65+" */
    public static String household(AidRequest request) {
        if (request == null) {
            return "";
        }
        Properties data = ResidentRequests.details(request);
        int people = request.getHouseholdSize();
        String line = people + (people == 1 ? " person" : " people");
        int children = number(data.getProperty("children", ""));
        int older = number(data.getProperty("older", ""));
        if (children > 0) {
            line += " · " + children + (children == 1 ? " child" : " children");
        }
        if (older > 0) {
            line += " · " + older + (older == 1 ? " adult 65+" : " adults 65+");
        }
        return line;
    }

    /** What the household asked for */
    public static String needs(AidRequest request) {
        if (request == null) {
            return "";
        }
        Properties data = ResidentRequests.details(request);
        String needs = data.getProperty("needs", "").trim();
        String other = data.getProperty("otherText", "").trim();
        if (needs.isEmpty() || needs.equals(needs.toLowerCase(Locale.ROOT))) {
            // Older requests only saved the category, such as "water"
            needs = needs.isEmpty() ? title(request.getCategory())
                    : Character.toUpperCase(needs.charAt(0)) + needs.substring(1);
        }
        return other.isEmpty() ? needs : needs + " · " + other;
    }

    /** How soon help is needed */
    public static String urgency(AidRequest request) {
        String urgency = ResidentRequests.details(request).getProperty("urgencyText", "").trim();
        return urgency.isEmpty() ? "Non-emergency" : urgency;
    }

    /** The resident's description of their situation */
    public static String situation(AidRequest request) {
        Properties data = ResidentRequests.details(request);
        String situation = data.getProperty("situation", "").trim();
        if (situation.isEmpty()) {
            situation = data.getProperty("originalNote", "").trim();
        }
        return situation;
    }

    public static String accessNotes(AidRequest request) {
        Properties data = ResidentRequests.details(request);
        String instructions = data.getProperty("instructions", "").trim();
        String access = data.getProperty("accessibility", "").trim();
        String notes = (instructions + " " + access).trim();
        return notes.isEmpty() ? "No access notes were added. Call before arriving." : notes;
    }

    /** Contact phone and preferred method */
    public static String contact(AidRequest request) {
        if (request == null) {
            return "";
        }
        Properties data = ResidentRequests.details(request);
        String phone = data.getProperty("phone", "").trim();
        if (phone.isEmpty() && request.getRequester() != null) {
            phone = value(request.getRequester().getPhoneNumber(), "");
        }
        String line = phone.isEmpty() ? "No phone number on file" : phone;
        String method = data.getProperty("contactText", "").trim();
        String time = data.getProperty("safeTime", "").trim();
        if (!method.isEmpty()) {
            line += " · " + method;
        }
        if (!time.isEmpty()) {
            line += " · " + time;
        }
        return line;
    }

    /** Full name of the person who made the request. */
    public static String residentName(AidRequest request) {
        if (request == null || request.getRequester() == null) {
            return "Resident";
        }
        return value(request.getRequester().getFullName(), "Resident");
    }

    /** "Denise’s household" */
    public static String householdName(AidRequest request) {
        return firstName(request == null ? null : request.getRequester()) + "’s household";
    }

    /** A user's first name. */
    public static String firstName(User user) {
        if (user == null || user.getFullName() == null || user.getFullName().trim().isEmpty()) {
            return "there";
        }
        return user.getFullName().trim().split("\\s+")[0];
    }

    /** "12 min drive", or "" when the distance is unknown. */
    public static String drive(double minutes) {
        if (minutes <= 0 || minutes == Double.MAX_VALUE || Double.isNaN(minutes)) {
            return "";
        }
        return Math.round(minutes) + " min drive";
    }

   
    
    public static String join(String... parts) {
        StringBuilder line = new StringBuilder();
        for (String part : parts) {
            if (part != null && !part.trim().isEmpty()) {
                if (line.length() > 0) {
                    line.append(" · ");
                }
                line.append(part.trim());
            }
        }
        return line.toString();
    }

    private static String value(String text, String fallback) {
        return text == null || text.trim().isEmpty() ? fallback : text.trim();
    }

    private static int number(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
