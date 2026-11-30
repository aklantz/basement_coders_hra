package com.model;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Facade between the UI and the rest of the system. Passes work on to the
 * directories and keeps track of the user who is logged in.
 *
 * @author Austin Lantz
 */
public class ReliefApplication {
	private static ReliefApplication reliefApplication;
	private UserDirectory userDirectory;
	private AidRequestDirectory aidRequestDirectory;
	private ShelterDirectory shelterDirectory;
	private HurricaneDirectory hurricaneDirectory;
	private TripExporter tripExporter;
	private User currentUser;

	/**
	 * Creates the facade and gets the directories it passes work on to.
	 * Nobody is logged in at first.
	 */
	private ReliefApplication() {
		userDirectory = UserDirectory.getInstance();
		aidRequestDirectory = AidRequestDirectory.getInstance();
		shelterDirectory = ShelterDirectory.getInstance();
		hurricaneDirectory = HurricaneDirectory.getInstance();
		tripExporter = new TripExporter(shelterDirectory);
		currentUser = null;
	}

	/**
	 * Gets the single instance of the facade, creating it if needed.
	 *
	 * @return the facade
	 */
	public static ReliefApplication getInstance() {
		if (reliefApplication == null)
			reliefApplication = new ReliefApplication();
		return reliefApplication;
	}

	/**
	 * Creates a new account and saves it.
	 *
	 * @param username the username for the account
	 * @param password the password for the account
	 * @param firstName the user's first name
	 * @param lastName the user's last name
	 * @param dateOfBirth the user's date of birth
	 * @param homeAddress the user's home address
	 * @param emailAddress the user's email address
	 * @param phoneNumber the user's phone number
	 * @param userType the kind of account to create
	 * @return the new user, or null if the account could not be created
	 */
	public User createAccount(String username, String password, String firstName, String lastName,
			LocalDate dateOfBirth, String homeAddress, String emailAddress, String phoneNumber,
			USERTYPE userType) {
		return userDirectory.createUser(username, password, firstName + " " + lastName,
				dateOfBirth, homeAddress, emailAddress, phoneNumber, userType);
	}

	/**
	 * Logs a user in and remembers them as the current user.
	 *
	 * @param username the username
	 * @param password the password
	 * @return the user, or null if the username or password is wrong
	 */
	public User login(String username, String password) {
		currentUser = userDirectory.getUser(username, password);
		return currentUser;
	}

	/**
	 * Logs the current user out.
	 *
	 * @return true if someone was logged out, false if nobody was logged in
	 */
	public boolean logout() {
		boolean wasLoggedIn = isLoggedIn();
		currentUser = null;
		return wasLoggedIn;
	}

	/**
	 * Checks whether someone is logged in.
	 *
	 * @return true if a user is logged in
	 */
	public boolean isLoggedIn() {
		return currentUser != null;
	}

	/**
	 * Gets the user who is logged in.
	 *
	 * @return the current user, or null if nobody is logged in
	 */
	public User getCurrentUser() {
		return currentUser;
	}

	/**
	 * Finds a user by id.
	 *
	 * @param userId the user's id
	 * @return the user, or null if not found
	 */
	public User getUserById(UUID userId) {
		return userDirectory.getUserById(userId);
	}

	/**
	 * Finds the users whose home address is in a zip code.
	 *
	 * @param zipCode the zip code
	 * @return the matching users
	 */
	public ArrayList<User> getUsersByZipCode(String zipCode) {
		return userDirectory.getUsersByZipCode(zipCode);
	}

	/**
	 * Gets the coordinators whose accounts are waiting for approval.
	 *
	 * @return the pending coordinators
	 */
	public ArrayList<Coordinator> getPendingCoordinators() {
		return userDirectory.getPendingCoordinators();
	}

	/**
	 * Gets every shelter in the system.
	 *
	 * @return all shelters
	 */
	public ArrayList<Shelter> getAllShelters() {
		return shelterDirectory.getShelters();
	}

	/**
	 * Gets the active shelters in the zip codes the hurricane affects.
	 *
	 * @return the active shelters
	 */
	public ArrayList<Shelter> getShelterDirectory() {
		return shelterDirectory.getActiveShelters(hurricaneDirectory.getAffectedZipCodes());
	}

	/**
	 * Gets every aid request, so volunteers can see which ones are already being handled.
	 *
	 * @return all requests
	 */
	public ArrayList<AidRequest> getRequests() {
		return aidRequestDirectory.getRequests();
	}

	/**
	 * Gets the open requests for the logged-in volunteer. Recommended requests come first,
	 * and each one says why it is or is not recommended.
	 *
	 * @return the open requests, or an empty list if the user is not a volunteer
	 * @throws IOException if a map lookup fails
	 * @throws InterruptedException if a map request is interrupted
	 */
	public ArrayList<RecommendedRequest> getRecommendedRequests()
			throws IOException, InterruptedException {
		return aidRequestDirectory.getRecommendedRequests(currentUser);
	}

	/**
	 * Gets the requests assigned to the logged-in volunteer.
	 *
	 * @return the assigned requests, or an empty list if nobody is logged in
	 */
	public ArrayList<AidRequest> getAssignedRequests() {
		return isLoggedIn() ? aidRequestDirectory.getRequestsAssignedTo(currentUser)
				: new ArrayList<AidRequest>();
	}

	/**
	 * Finds the nearest available shelter for an aid request.
	 *
	 * @param request the request to find a shelter for
	 * @return the nearest available shelter, or null if the request is null
	 *         or no shelter is found
	 * @throws IOException if a map lookup fails
	 * @throws InterruptedException if a map request is interrupted
	 */
	public Shelter findNearestShelter(AidRequest request)
			throws IOException, InterruptedException {
		return shelterDirectory.findNearestShelter(request);
	}

	/**
	 * Finds the shelter closest by driving distance that can take a request's family.
	 * It must have room for everyone, accept the family's pets, and have medical staff
	 * if the request needs medical assistance.
	 *
	 * @param request the request to find a shelter for
	 * @return the suitable shelter, or null if there is none
	 * @throws IOException if a map lookup fails
	 * @throws InterruptedException if a map request is interrupted
	 */
	public Shelter findSuitableShelter(AidRequest request)
			throws IOException, InterruptedException {
		return shelterDirectory.findSuitableShelter(request);
	}

	/**
	 * Assigns an open request to the logged-in volunteer and saves the shelter they chose.
	 * The request becomes ASSIGNED.
	 *
	 * @param requestId the id of the request
	 * @param shelter the shelter the volunteer selected
	 * @return true if the request was assigned
	 */
	public boolean assignRequestToMe(UUID requestId, Shelter shelter) {
		return aidRequestDirectory.assignToVolunteer(currentUser, requestId, shelter);
	}

	/**
	 * Gets the shelter that was selected when a request was assigned.
	 *
	 * @param request the request
	 * @return the selected shelter, or null if none was selected
	 */
	public Shelter getSelectedShelter(AidRequest request) {
		return request == null ? null : shelterDirectory.getShelterById(request.getShelterId());
	}

	/**
	 * Gets driving directions between two addresses.
	 *
	 * @param fromAddress where the trip starts
	 * @param toAddress where the trip ends
	 * @return one direction per entry, or an empty list if either address is invalid
	 * @throws IOException if a map lookup fails
	 * @throws InterruptedException if a map request is interrupted
	 */
	public ArrayList<String> getDirections(String fromAddress, String toAddress)
			throws IOException, InterruptedException {
		return shelterDirectory.getDirections(fromAddress, toAddress);
	}

	/**
	 * Writes a printable .txt file with the trip information for a request.
	 *
	 * @param request the request being handled
	 * @param shelter the shelter the family is going to
	 * @param filePath where to save the file
	 * @return true if the file was written, false if nobody is logged in or the export failed
	 */
	public boolean exportTripInformation(AidRequest request, Shelter shelter, String filePath) {
		return isLoggedIn() && tripExporter.export(currentUser, request, shelter, filePath);
	}

	/**
	 * Creates an aid request for the logged-in user.
	 *
	 * @param category the kind of aid needed
	 * @param householdSize how many people need aid
	 * @param streetAddress where the aid is needed
	 * @return the new request, or null if creation fails
	 */
	public AidRequest createAidRequest(RequestCategory category, int householdSize,
			String streetAddress) {
		return aidRequestDirectory.createAidRequest(
				currentUser, category, householdSize, streetAddress);
	}

	/**
	 * Creates an aid request with a note for the logged-in user.
	 *
	 * @param category the kind of aid needed
	 * @param householdSize how many people need aid
	 * @param streetAddress where the aid is needed
	 * @param note a note to leave in the aid request
	 * @return the new request, or null if creation fails
	 */
	public AidRequest createAidRequest(RequestCategory category, int householdSize,
			String streetAddress, String note) {
		return aidRequestDirectory.createAidRequest(
				currentUser, category, householdSize, streetAddress, note);
	}

	/**
	 * Marks a request complete if the logged-in user's role allows it.
	 *
	 * @param requestId the id of the request
	 * @return true if the request was completed
	 * @throws SecurityException if the user's role is not allowed to complete requests
	 */
	public boolean completeRequest(UUID requestId) {
		return aidRequestDirectory.completeRequest(currentUser, requestId);
	}

	/**
	 * Finds the open aid request made by a user.
	 *
	 * @param username the username of the person who made the request
	 * @return their request, or null if they don't have one
	 */
	public AidRequest getRequestFrom(String username) {
		User requester = userDirectory.getUser(username);
		if (requester == null) {
			return null;
		}
		return aidRequestDirectory.getRequest(requester.getUserId());
	}

	/**
	 * Gets the shelter run by the logged-in shelter manager.
	 *
	 * @return the manager's shelter, or null if the user is not a shelter manager
	 */
	public Shelter getMyShelter() {
		if (!(currentUser instanceof ShelterManager)) {
			return null;
		}
		ShelterManager manager = (ShelterManager) currentUser;
		return shelterDirectory.getShelterById(manager.getShelterId());
	}

	/**
	 * Checks people and their pets into the logged-in manager's shelter and saves.
	 * Only the people count toward the shelter's occupancy; pets are recorded separately.
	 *
	 * @param people the names of the people being checked in
	 * @param pets the pets being checked in
	 * @return true if they were checked in, false if the user isn't a shelter manager
	 *         or the shelter doesn't have room
	 */
	public boolean checkInToShelter(ArrayList<String> people, ArrayList<String> pets) {
		Shelter shelter = getMyShelter();
		if (shelter == null) {
			return false;
		}
		return shelter.checkIn(people, pets) && shelterDirectory.save();
	}

	/**
	 * Checks members of the logged-in user's household into a shelter when they
	 * arrive. Only people count toward the shelter's occupancy; pets are recorded
	 * separately. Shelter staff still verify the arrival in person.
	 *
	 * @param shelterId the shelter they arrived at
	 * @param people the names of the people arriving
	 * @param pets the names of the pets arriving
	 * @return true if they were checked in and saved, false if nobody is logged in,
	 *         the shelter is closed or full, or someone is already checked in there
	 */
	public boolean checkInMyHouseholdToShelter(UUID shelterId, ArrayList<String> people,
			ArrayList<String> pets) {
		if (!isLoggedIn() || shelterId == null || people == null || people.isEmpty()) {
			return false;
		}
		// Nobody can be checked in at two shelters at once
		for (String person : people) {
			if (findShelterHousing(person, false) != null) {
				return false;
			}
		}
		for (Shelter shelter : shelterDirectory.getShelters()) {
			if (shelter != null && shelterId.equals(shelter.getResourceId())) {
				return shelter.checkIn(people, pets) && shelterDirectory.save();
			}
		}
		return false;
	}

	/**
	 * Finds the shelter a person or pet is checked in at.
	 *
	 * @param name the person's or pet's name
	 * @param pet true to look for a pet (pets are saved like "Buddy (dog)")
	 * @return the shelter, or null if they aren't checked in anywhere
	 */
	public Shelter findShelterHousing(String name, boolean pet) {
		for (Shelter shelter : shelterDirectory.getShelters()) {
			if (shelter == null) {
				continue;
			}
			for (String entry : pet ? shelter.getPets() : shelter.getOccupants()) {
				if (entry.equals(name) || (pet && entry.startsWith(name + " ("))) {
					return shelter;
				}
			}
		}
		return null;
	}

	/**
	 * Creates a household for the logged-in user and saves it.
	 *
	 * @param householdName the name of the household
	 * @return false if nobody is logged in or the household already exists
	 */
	public boolean createHousehold(String householdName) {
		return isLoggedIn() && currentUser.addHousehold(householdName) && userDirectory.save();
	}

	/**
	 * Adds a person to one of the logged-in user's households and saves.
	 *
	 * @param householdName the name of the household
	 * @param memberName the person's name
	 * @return false if nobody is logged in, the household doesn't exist,
	 *         or the person is already in it
	 */
	public boolean addHouseholdMember(String householdName, String memberName) {
		return isLoggedIn() && currentUser.addHouseholdMember(householdName, memberName)
				&& userDirectory.save();
	}

	/**
	 * Adds a person or pet, with details, to one of the logged-in user's households and saves.
	 *
	 * @param householdName the name of the household
	 * @param memberName the person's or pet's name
	 * @param age the person's age (use 0 for a pet)
	 * @param petType the kind of pet, such as "dog", or null for a person
	 * @param medicalNote the medical assistance needed, or null if none
	 * @return false if nobody is logged in, the household doesn't exist,
	 *         or the member is already in it
	 */
	public boolean addHouseholdMember(String householdName, String memberName, int age,
			String petType, String medicalNote) {
		return isLoggedIn() && currentUser.addHouseholdMember(householdName, memberName, age,
				petType, medicalNote) && userDirectory.save();
	}

	/**
	 * Checks in a household member with a safety status and saves.
	 *
	 * @param householdName the name of the household
	 * @param memberName the person's name
	 * @param safetyStatus the status to record
	 * @return false if nobody is logged in or the household or person doesn't exist
	 */
	public boolean checkInHouseholdMember(String householdName, String memberName,
			SafetyStatus safetyStatus) {
		return isLoggedIn()
				&& currentUser.checkInHouseholdMember(householdName, memberName, safetyStatus)
				&& userDirectory.save();
	}

	/**
	 * Gets the logged-in user's households.
	 *
	 * @return the households, or an empty list if nobody is logged in
	 */
	public ArrayList<Household> getHouseholds() {
		return isLoggedIn() ? currentUser.getHouseholds() : new ArrayList<Household>();
	}

	/**
	 * Records who did what to which item.
	 *
	 * @param action what was done, such as LOGIN
	 * @param entityType the kind of item it was done to, such as User
	 * @param entityId the id of that item
	 */
	public void logAction(String action, String entityType, UUID entityId) {
		// TODO: record who did what to which entity (audit log)
	}
    /** Saves pending request changes only for the current requester. */
    public boolean editMyRequest(UUID requestId, String expectedVersion, RequestCategory category,
                                 int people, String address, String note) {
        return new ResidentRequests(aidRequestDirectory.getRequests(), aidRequestDirectory::save)
                .edit(currentUser, requestId, expectedVersion, category, people, address, note);
    }

    /** Closes an unassigned, pending request only for its requester. */
    public boolean cancelMyRequest(UUID requestId, String expectedVersion) {
        return new ResidentRequests(aidRequestDirectory.getRequests(), aidRequestDirectory::save)
                .cancel(currentUser, requestId, expectedVersion);
    }

    /** Updates the signed-in user's profile with duplicate-email and persistence checks. */
    public boolean updateMyProfile(String fullName, String address, String email, String phone) {
        return new ResidentAccount(userDirectory.getUsers(), userDirectory::save)
                .updateProfile(currentUser, fullName, address, email, phone);
    }

    /** Creates a household and rolls back if it cannot be saved. */
    public boolean createMyHousehold(String name) {
        return new ResidentAccount(userDirectory.getUsers(), userDirectory::save).addHousehold(currentUser, name);
    }

    /** Adds a household member and rolls back if it cannot be saved. */
    public boolean addMyHouseholdMember(String household, String name, int age) {
        return new ResidentAccount(userDirectory.getUsers(), userDirectory::save)
                .addMember(currentUser, household, name, age);
    }

    
    /**
     * Gets the user's household 
     *
     * @return the household, or null if they haven't created one
     */
    public Household getMyHousehold() {
        if (!isLoggedIn()) {
            return null;
        }
        for (Household household : currentUser.getHouseholds()) {
            if (currentUser.getUserId().equals(household.getHouseholdOwnerUUID())) {
                return household;
            }
        }
        return null;
    }

    /**
     * Adds a person or pet to the logged-in user's household, creating the
     * household first if the user doesn't have one.
     *
     * @param name the member's name
     * @param age the member's age in years
     * @param petType the kind of pet, or null for a person
     * @param medicalNote a medical note, or null if none
     * @return true if the member was added and saved
     */
    public boolean addMemberToMyHousehold(String name, int age, String petType, String medicalNote) {
        if (!isLoggedIn() || name == null || name.trim().isEmpty() || age < 0 || age > 130) {
            return false;
        }
        Household household = getMyHousehold();
        if (household == null) {
            String[] names = currentUser.getFullName() == null ? new String[0]
                    : currentUser.getFullName().trim().split("\\s+");
            String householdName = (names.length == 0 ? "My" : names[names.length - 1]) + " household";
            if (!createHousehold(householdName)) {
                return false;
            }
            household = getMyHousehold();
        }
        return addHouseholdMember(household.getHouseholdName(), name.trim(), age,
                petType, medicalNote == null || medicalNote.trim().isEmpty() ? null : medicalNote.trim());
    }

    /**
     * Changes a member of the user's household
     *
     * @param name the member's name
     * @param age the new age in years
     * @param petType the kind of pet, or null for a person
     * @param medicalNote the new medical note, or null if none
     * @return true if the member was changed and saved
     */
    public boolean updateMemberOfMyHousehold(String name, int age, String petType, String medicalNote) {
        Household household = getMyHousehold();
        if (household == null || age < 0 || age > 130) {
            return false;
        }
        for (HouseholdMember member : household.getMembers()) {
            if (member.getName().equals(name)) {
                int oldAge = member.getAge();
                String oldPet = member.getPetType();
                String oldNote = member.getMedicalNote();
                member.setAge(age);
                member.setPetType(petType);
                member.setMedicalNote(medicalNote == null || medicalNote.trim().isEmpty()
                        ? null : medicalNote.trim());
                if (userDirectory.save()) {
                    return true;
                }
                member.setAge(oldAge);
                member.setPetType(oldPet);
                member.setMedicalNote(oldNote);
                return false;
            }
        }
        return false;
    }

    /**
     * The resident confirms they received their delivery. The volunteer's
     * task is completed (if the volunteer hadn't submitted it yet) and the request
     * becomes FULFILLED
     *
     * @param requestId the resident's request
     * @return true if the request was marked fulfilled and saved
     */
    public boolean confirmMyReceipt(UUID requestId) {
        AidRequest request = aidRequestDirectory.getRequestById(requestId);
        if (request == null || !ResidentRequests.belongsTo(request, currentUser)
                || (request.getStatus() != RequestStatus.ASSIGNED
                && request.getStatus() != RequestStatus.IN_PROGRESS)) {
            return false;
        }
        RequestStatus oldStatus = request.getStatus();
        String oldNote = request.getNote();
        for (TaskAssignment task : request.getAssignments()) {
            if (task.getStatus() == TaskStatus.PENDING) {
                task.acceptAssignment();
            }
            if (task.getStatus() == TaskStatus.ACCEPTED) {
                task.confirmCompletion();
            }
        }
        request.updateStatus(RequestStatus.FULFILLED);
        saveDetail(request, "receivedAt", java.time.LocalDateTime.now().toString());
        if (!aidRequestDirectory.save()) {
            request.updateStatus(oldStatus);
            request.updateResidentDetails(request.getCategory(), request.getHouseholdSize(),
                    request.getStreetAddress(), oldNote);
            return false;
        }
        return true;
    }

    /**
     * The resident reports a problem with their request, such as a
     * delivery that didn't arrive. The problem is saved with the request so
     * coordinators can see it
     *
     * @param requestId the resident's request
     * @param problem what went wrong
     * @return true if the problem was saved
     */
    public boolean reportProblemWithMyRequest(UUID requestId, String problem) {
        AidRequest request = aidRequestDirectory.getRequestById(requestId);
        if (request == null || !ResidentRequests.belongsTo(request, currentUser)
                || problem == null || problem.trim().isEmpty()) {
            return false;
        }
        String oldNote = request.getNote();
        saveDetail(request, "problem", problem.trim() + " (reported "
                + java.time.LocalDateTime.now().withNano(0) + ")");
        if (!aidRequestDirectory.save()) {
            request.updateResidentDetails(request.getCategory(), request.getHouseholdSize(),
                    request.getStreetAddress(), oldNote);
            return false;
        }
        return true;
    }

    /**
     * The logged-in resident sends an expired request again. A new request is
     * created with the same details; the expired one stays as it was.
     *
     * @param requestId the expired request
     * @return the new request, or null if it could not be created
     */
    public AidRequest resubmitMyRequest(UUID requestId) {
        AidRequest old = aidRequestDirectory.getRequestById(requestId);
        if (old == null || !ResidentRequests.belongsTo(old, currentUser)
                || old.getStatus() != RequestStatus.EXPIRED) {
            return null;
        }
        java.util.Properties details = ResidentRequests.details(old);
        details.remove("receivedAt");
        details.remove("problem");
        details.remove("cancelledAt");
        details.remove("originalNote");
        return createAidRequest(old.getCategory(), old.getHouseholdSize(),
                old.getStreetAddress(), ResidentRequests.encodeDetails(details));
    }

    /** Stores one extra detail in the request's saved form data. */
    private void saveDetail(AidRequest request, String key, String value) {
        java.util.Properties details = ResidentRequests.details(request);
        details.setProperty(key, value);
        request.updateResidentDetails(request.getCategory(), request.getHouseholdSize(),
                request.getStreetAddress(), ResidentRequests.encodeDetails(details));
    }

    /**
     * Gets the logged in volunteer
     *
     * @return the volunteer, or null if the current user is not a volunteer
     */
    public Volunteer getCurrentVolunteer() {
        return currentUser instanceof Volunteer ? (Volunteer) currentUser : null;
    }

    /**
     * Gets the open requests a volunteer could take
     * Requests the volunteer declined
     * Requests matching the volunteer's skills come first
     *
     * @return the open requests, or an empty list if the user is not a volunteer
     */
    public ArrayList<AidRequest> getOpenRequestsForVolunteer() {
        ArrayList<AidRequest> open = new ArrayList<>();
        Volunteer volunteer = getCurrentVolunteer();
        if (volunteer == null) {
            return open;
        }
        for (AidRequest request : aidRequestDirectory.getRequests()) {
            if (request.getStatus() == RequestStatus.SUBMITTED && !request.isDuplicate()
                    && !volunteer.getDeclinedRequests().contains(request.getRequestId())
                    && !isMine(request, volunteer)) {
                open.add(request);
            }
        }
        open.sort((a, b) -> Boolean.compare(volunteer.hasSkill(b.getCategory()),
                volunteer.hasSkill(a.getCategory())));
        return open;
    }

   

    public TaskAssignment getMyTask(AidRequest request) {
        Volunteer volunteer = getCurrentVolunteer();
        if (volunteer == null || request == null) {
            return null;
        }
        TaskAssignment mine = null;
        for (TaskAssignment task : request.getAssignments()) {
            if (task.getVolunteer() != null
                    && task.getVolunteer().getUserId().equals(volunteer.getUserId())) {
                mine = task;
            }
        }
        return mine;
    }

    /**
     * Gets every task the volunteer has except ones they returned
     *
     * @return the tasks, newest first
     */
    public ArrayList<TaskAssignment> getMyTasks() {
        ArrayList<TaskAssignment> tasks = new ArrayList<>();
        for (AidRequest request : getAssignedRequests()) {
            TaskAssignment task = getMyTask(request);
            if (task != null && task.getStatus() != TaskStatus.CANCELLED) {
                tasks.add(task);
            }
        }
        tasks.sort((a, b) -> {
            if (a.getAssignedAt() == null || b.getAssignedAt() == null) {
                return 0;
            }
            return b.getAssignedAt().compareTo(a.getAssignedAt());
        });
        return tasks;
    }


    public boolean acceptRequest(UUID requestId) {
        AidRequest request = aidRequestDirectory.getRequestById(requestId);
        if (getCurrentVolunteer() == null || request == null) {
            return false;
        }
        Shelter shelter = null;
        try {
            shelter = shelterDirectory.findSuitableShelter(request);
            if (shelter == null) {
                shelter = shelterDirectory.findNearestShelter(request);
            }
        } catch (Exception exception) {
            shelter = null;
        }
        if (shelter == null) {
            for (Shelter candidate : shelterDirectory.getShelters()) {
                if (candidate.getStatus() != ShelterStatus.CLOSED) {
                    shelter = candidate;
                    break;
                }
            }
        }
        return assignRequestToMe(requestId, shelter);
    }

    /**
	 * The volunteer accepts an offer from a coordinator.
	 *
	 * @param requestId the request that was offered
	 * @return true if the offer was accepted and saved
	 */
    public boolean acceptOffer(UUID requestId) {
        TaskAssignment task = getMyTask(aidRequestDirectory.getRequestById(requestId));
        if (task == null || !task.isOffer()) {
            return false;
        }
        task.setOffer(false);
        if (!aidRequestDirectory.save()) {
            task.setOffer(true);
            return false;
        }
        return true;
    }

	/**
	 * The volunteer starts a task they accepted.
	 *
	 * @param requestId the request the task is for
	 * @return true if the task was started and saved
	 */
    public boolean startTask(UUID requestId) {
        TaskAssignment task = getMyTask(aidRequestDirectory.getRequestById(requestId));
        if (task == null) {
            return false;
        }
        if (task.getStatus() == TaskStatus.ACCEPTED) {
            return true;
        }
        task.acceptAssignment();
        return task.getStatus() == TaskStatus.ACCEPTED && aidRequestDirectory.save();
    }

    /**
     * The  volunteer submits a finished delivery
	 * The task becomes COMPLETED
     * and the request waits for the resident to confirm they received it
     *
     * @param requestId the request that was delivered
     * @param note what was delivered and how
     * @return true if the delivery was saved
     */
    public boolean submitDelivery(UUID requestId, String note) {
        TaskAssignment task = getMyTask(aidRequestDirectory.getRequestById(requestId));
        if (task == null) {
            return false;
        }
        if (task.getStatus() == TaskStatus.PENDING) {
            task.acceptAssignment();
        }
        task.confirmCompletion();
        task.setNote(note);
        return task.getStatus() == TaskStatus.COMPLETED && aidRequestDirectory.save();
    }

    /**
     * The volunteer gives a task back so it can be reassigned
     *
     * @param requestId the request to give back
     * @param reason why the volunteer cannot complete it
     * @return true if the task was returned and saved
     */
    public boolean returnTask(UUID requestId, String reason) {
        TaskAssignment task = getMyTask(aidRequestDirectory.getRequestById(requestId));
        if (task == null || task.getStatus() == TaskStatus.COMPLETED
                || task.getStatus() == TaskStatus.CANCELLED) {
            return false;
        }
        task.cancel(reason);
        return aidRequestDirectory.save();
    }

    /**
     * The n volunteer says an open request is not a good fit, so it
     * stops showing up in their recommendations
     *
     * @param requestId the request to hide
     * @param reason why it is not a good fit
     * @return true if the choice was saved
     */
    public boolean declineRequest(UUID requestId, String reason) {
        Volunteer volunteer = getCurrentVolunteer();
        if (volunteer == null || requestId == null) {
            return false;
        }
        if (!volunteer.getDeclinedRequests().contains(requestId)) {
            volunteer.getDeclinedRequests().add(requestId);
        }
        logAction("DECLINE: " + reason, "AidRequest", requestId);
        return userDirectory.save();
    }

    /**
     * Turns the volunteer's availability on or off.
     *
     * @param available true to take new requests
     * @return true if the change was saved
     */
    public boolean setVolunteerAvailable(boolean available) {
        Volunteer volunteer = getCurrentVolunteer();
        if (volunteer == null) {
            return false;
        }
        volunteer.setAvailable(available);
        return userDirectory.save();
    }

    /**
     * Changes the volunteer's skills
     *
     * @param skills the new skills
     * @return true if the change was saved
     */
    public boolean updateVolunteerSkills(ArrayList<RequestCategory> skills) {
        Volunteer volunteer = getCurrentVolunteer();
        if (volunteer == null || skills == null || skills.isEmpty()) {
            return false;
        }
        volunteer.setSkills(skills);
        return userDirectory.save();
    }

    /**
     * Changes the ZIP codes the logged in volunteer serves
     *
     * @param zipCodes the ZIP codes, such as "29401, 29403"
     * @return true if the change was saved
     */

    public boolean updateVolunteerZipCodes(String zipCodes) {
        Volunteer volunteer = getCurrentVolunteer();
        if (volunteer == null || zipCodes == null || zipCodes.trim().isEmpty()) {
            return false;
        }
        volunteer.setHomeAddress(zipCodes.trim());
        return userDirectory.save();
    }

    private boolean isMine(AidRequest request, Volunteer volunteer) {
        return request.getRequester() != null
                && request.getRequester().getUserId().equals(volunteer.getUserId());
    }
}