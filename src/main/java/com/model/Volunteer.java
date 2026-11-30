package com.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

/**
 * A volunteer of the hurricane relief application.
 *
 * @author Austin Lantz
 */
public class Volunteer extends User {

    private RequestCategory specialty;
    private ArrayList<RequestCategory> skills = new ArrayList<>();
    private boolean available = true;
    private ArrayList<UUID> declinedRequests = new ArrayList<>();

    /**
     * Creates a volunteer with no specialty selected.
     *
     * @param userId the user's unique id
     * @param username the username
     * @param passwordHash the stored password hash
     * @param fullName the user's full name
     * @param dateOfBirth the user's date of birth
     * @param homeAddress the user's home address
     * @param emailAddress the user's email address
     * @param phoneNumber the user's phone number
     * @param login the login value passed to User
     */
    public Volunteer(UUID userId, String username, String passwordHash,
                     String fullName, LocalDate dateOfBirth,
                     String homeAddress, String emailAddress,
                     String phoneNumber, String login) {
        super(userId, username, passwordHash, fullName, dateOfBirth,
                homeAddress, emailAddress, phoneNumber, login);
    }

    /**
     * Gets this user's type.
     *
     * @return the volunteer user type
     */
    @Override
    public USERTYPE getType() {
        return USERTYPE.VOLUNTEER;
    }

    /**
     * Gets the volunteer's specialty.
     *
     * @return the specialty, or null if none is selected
     */
    public RequestCategory getSpecialty() {
        return specialty;
    }

    /**
     * Sets the volunteer's specialty.
     *
     * @param specialty the specialty, or null to clear it
     */
    public void setSpecialty(RequestCategory specialty) {
        this.specialty = specialty;
    }

    /**
     * Gets the kinds of help this volunteer can contribute
     *
     * @return the volunteer's skills 
     */
    public ArrayList<RequestCategory> getSkills() {
        return skills;
    }

    /**
     * Sets the kinds of help this volunteer can give - first skill is the specialty.
     *
     * @param skills the new skills
     */
    public void setSkills(ArrayList<RequestCategory> skills) {
        this.skills = skills == null ? new ArrayList<RequestCategory>() : skills;
        specialty = this.skills.isEmpty() ? null : this.skills.get(0);
    }

    /**
     * Checks whether request categories match volunteer skills
     *
     * @param category the category to check
     * @return true if the volunteer has that skill
     */
    public boolean hasSkill(RequestCategory category) {
        return category != null && (skills.contains(category) || category == specialty);
    }

    
    public boolean isAvailable() {
        return available;
    }

    
    public void setAvailable(boolean available) {
        this.available = available;
    }

    
    public ArrayList<UUID> getDeclinedRequests() {
        return declinedRequests;
    }
}