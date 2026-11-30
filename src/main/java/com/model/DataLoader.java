package com.model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.time.LocalDate;
import java.util.UUID;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

/**
 * Loads data from the JSON files.
 */
public class DataLoader extends DataConstants {

    /**
     * Loads all users from the users file.
     *
     * @return a list of users
     */
    public static ArrayList<User> getUsers() {
        ArrayList<User> users = new ArrayList<User>();
        

        try (BufferedReader reader = getReaderFromFile(USER_FILE, "/data/users.json")) {
            JSONParser parser = new JSONParser();
            JSONArray usersJSON = (JSONArray) parser.parse(reader);

            for (Object obj : usersJSON) {
                JSONObject userJSON = (JSONObject) obj;

                UUID id = UUID.fromString((String) userJSON.get(USER_ID));
                String username = (String) userJSON.get(USER_USERNAME);
                String password = (String) userJSON.get(USER_PASSWORD);
                String fullName = (String) userJSON.get(USER_FULL_NAME);
                LocalDate dateOfBirth = LocalDate.parse((String) userJSON.get(USER_DOB));
                String address = (String) userJSON.get(USER_ADDRESS);
                String email = (String) userJSON.get(USER_EMAIL);
                String phone = (String) userJSON.get(USER_PHONE);
                USERTYPE type = USERTYPE.valueOf((String) userJSON.get(USER_TYPE));

                User user = createUser(type, id, username, password, fullName,
                        dateOfBirth, address, email, phone);

                if (user instanceof ShelterManager && userJSON.get(USER_SHELTER_ID) != null) {
                    ((ShelterManager) user).setShelterId(
                            UUID.fromString((String) userJSON.get(USER_SHELTER_ID)));
                }

                // loading a volunteer's specialty
                if (user instanceof Volunteer && userJSON.get(USER_SPECIALTY) != null) {
                    ((Volunteer) user).setSpecialty(
                            RequestCategory.valueOf((String) userJSON.get(USER_SPECIALTY)));
                }

                // loading a volunteer's skills, availability and declined requests
                if (user instanceof Volunteer) {
                    Volunteer volunteer = (Volunteer) user;
                    RequestCategory specialty = volunteer.getSpecialty();
                    if (userJSON.get(USER_SKILLS) != null) {
                        ArrayList<RequestCategory> skills = new ArrayList<>();
                        for (Object skill : (JSONArray) userJSON.get(USER_SKILLS)) {
                            skills.add(RequestCategory.valueOf((String) skill));
                        }
                        volunteer.setSkills(skills);
                    }
                    if (specialty != null) {
                        volunteer.setSpecialty(specialty);
                    }
                    volunteer.setAvailable(!Boolean.FALSE.equals(userJSON.get(USER_AVAILABLE)));
                    if (userJSON.get(USER_DECLINED) != null) {
                        for (Object declined : (JSONArray) userJSON.get(USER_DECLINED)) {
                            volunteer.getDeclinedRequests().add(UUID.fromString((String) declined));
                        }
                    }
                }

                if (user != null) {
                    user.setAccountStatus(AccountStatus.valueOf((String) userJSON.get(USER_ACCOUNT_STATUS)));
                    user.setSafetyStatus(SafetyStatus.valueOf((String) userJSON.get(USER_SAFETY_STATUS)));
                    JSONArray householdsJSON = (JSONArray) userJSON.get("households");
                    if (householdsJSON == null) {
                        // Accept user files saved before the Household refactor.
                        householdsJSON = (JSONArray) userJSON.get("houseHoldMembers");
                    }
                    if (householdsJSON != null) {
                        loadHouseholds(user, householdsJSON);
                    }
                    users.add(user);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

    /**
     * Loads a user's households from JSON and adds them to the user.
     *
     * @param user the user who owns the households
     * @param householdsJSON the saved households
     */
    private static void loadHouseholds(User user, JSONArray householdsJSON) {
        for (Object householdObj : householdsJSON) {
            JSONObject householdJSON = (JSONObject) householdObj;
            Household household = new Household(
                    UUID.fromString((String) householdJSON.get("householdOwnerUUID")),
                    (String) householdJSON.get("householdName"));

            for (Object memberObj : (JSONArray) householdJSON.get("members")) {
                JSONObject memberJSON = (JSONObject) memberObj;
                String name = (String) memberJSON.get("name");

                // age is 0 if it wasn't saved
                int age = 0;
                if (memberJSON.get(MEMBER_AGE) != null) {
                    age = ((Number) memberJSON.get(MEMBER_AGE)).intValue();
                }
                String petType = (String) memberJSON.get(MEMBER_PET_TYPE);
                String medicalNote = (String) memberJSON.get(MEMBER_MEDICAL_NOTE);

                household.addHouseholdMember(name, age, petType, medicalNote);
                household.checkIn(name, SafetyStatus.valueOf((String) memberJSON.get("safetyStatus")));
            }
            user.getHouseholds().add(household);
        }
    }

    /**
     * Creates the correct type of user based on the user's type.
     *
     * @return the new user, or null if the type is not recognized
     */

    private static User createUser(USERTYPE type, UUID id, String username, String password,
                                   String fullName, LocalDate dateOfBirth, String address,
                                   String email, String phone) {
        switch (type) {
            case VOLUNTEER:
                return new Volunteer(id, username, password, fullName,
                        dateOfBirth, address, email, phone, username);
            case COORDINATOR:
                return new Coordinator(id, username, password, fullName,
                        dateOfBirth, address, email, phone, username);
            case ADMIN:
                return new Admin(id, username, password, fullName,
                        dateOfBirth, address, email, phone, username);
            case RESIDENT:
                return new Resident(id, username, password, fullName,
                        dateOfBirth, address, email, phone, username);
            case SHELTER_MANAGER:
                // user is made, then the shelter id is created
                return new ShelterManager(id, username, password, fullName,
                        dateOfBirth, address, email, phone, username, null);
            default:
                return null;
        }
    }

    /**
     * Loads all shelters from the shelters file.
     *
     * @return a list of shelters
     */
    public static ArrayList<Shelter> getCachedShelters() {
        ArrayList<Shelter> shelters = new ArrayList<Shelter>();

        try (BufferedReader reader = getReaderFromFile(RESOURCE_FILE, "/data/shelters.json")) {
            JSONParser parser = new JSONParser();
            JSONArray sheltersJSON = (JSONArray) parser.parse(reader);

            for (Object obj : sheltersJSON) {
                JSONObject shelterJSON = (JSONObject) obj;

                UUID id = UUID.fromString((String) shelterJSON.get(SHELTER_ID));
                String name = (String) shelterJSON.get(SHELTER_NAME);
                int capacity = ((Number) shelterJSON.get(SHELTER_CAPACITY)).intValue();
                int occupancy = ((Number) shelterJSON.get(SHELTER_OCCUPANCY)).intValue();
                ShelterStatus status = ShelterStatus.valueOf((String) shelterJSON.get(SHELTER_STATUS));
                LocalDateTime lastUpdated = OffsetDateTime.parse(
                        (String) shelterJSON.get(SHELTER_LAST_UPDATED)).toLocalDateTime();

                Shelter shelter = new Shelter(
                        id,
                        name,
                        capacity,
                        occupancy,
                        status,
                        lastUpdated);
                shelter.setZipCode((String) shelterJSON.get(SHELTER_ZIP_CODE));
                shelter.setAddress(
                        (String) shelterJSON.get(SHELTER_STREET_ADDRESS),
                        (String) shelterJSON.get(SHELTER_CITY),
                        (String) shelterJSON.get(SHELTER_STATE));
                Number latitude = (Number) shelterJSON.get(SHELTER_LATITUDE);
                Number longitude = (Number) shelterJSON.get(SHELTER_LONGITUDE);
                if (latitude != null && longitude != null) {
                    shelter.setCoordinates(latitude.doubleValue(), longitude.doubleValue());
                }

                JSONArray inventoryJSON =
                        (JSONArray) shelterJSON.get("inventoryItems");

                if (inventoryJSON != null) {

                    ArrayList<InventoryItem> inventoryItems =
                            new ArrayList<>();

                    for (Object inventoryObject : inventoryJSON) {

                        JSONObject itemJSON =
                                (JSONObject) inventoryObject;

                        UUID itemId =
                                UUID.fromString(
                                        (String) itemJSON.get("itemId"));

                        String supplyType =
                                (String) itemJSON.get("supplyType");

                        int quantity =
                                ((Number) itemJSON.get("quantity"))
                                        .intValue();

                        int reorderThreshold =
                                ((Number) itemJSON.get("reorderThreshold"))
                                        .intValue();

                        inventoryItems.add(
                                new InventoryItem(
                                        itemId,
                                        supplyType,
                                        quantity,
                                        reorderThreshold));
                    }

                    shelter.setInventoryItems(inventoryItems);
                }

                // loading the people and pets staying at the shelter
                shelter.setOccupants(loadStringList((JSONArray) shelterJSON.get(SHELTER_OCCUPANTS)));
                shelter.setPets(loadStringList((JSONArray) shelterJSON.get(SHELTER_PETS)));

                
                
                shelter.setMedicalStaff(Boolean.TRUE.equals(shelterJSON.get(SHELTER_MEDICAL_STAFF)));
                shelter.setDogsAllowed(Boolean.TRUE.equals(shelterJSON.get(SHELTER_DOGS_ALLOWED)));

                shelters.add(shelter);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return shelters;
    }

    /**
     * Turns a array from json file into list
     *
     * @param array the saved list, or null if there isn't one
     *  @return the list or an empty list if nothing saved correctly
     */

    private static ArrayList<String> loadStringList(JSONArray array) {
        ArrayList<String> list = new ArrayList<String>();
        if (array == null) {
            return list;
        }
        for (Object item : array) {
            list.add((String) item);
        }

        return list;
    }

    /**
     * Loads all aid requests from the aid requests file.
     * Users must be loaded first, since each request links to its requester.
     *
     * @return a list of aid requests
     */
    public static ArrayList<AidRequest> getAidRequests() {
        ArrayList<AidRequest> requests = new ArrayList<AidRequest>();
        UserDirectory userDirectory = UserDirectory.getInstance();

        try (BufferedReader reader = getReaderFromFile(AID_REQUEST_FILE, "/data/aidrequests.json")) {
            JSONParser parser = new JSONParser();
            JSONArray requestsJSON = (JSONArray) parser.parse(reader);

            for (Object obj : requestsJSON) {
                JSONObject requestJSON = (JSONObject) obj;

                UUID requestId = UUID.fromString((String) requestJSON.get(REQUEST_ID));
                UUID requesterId = UUID.fromString((String) requestJSON.get(REQUEST_REQUESTER));
                User requester = userDirectory.getUserById(requesterId);
                RequestCategory category = RequestCategory.valueOf((String) requestJSON.get(REQUEST_CATEGORY));
                RequestStatus status = RequestStatus.valueOf((String) requestJSON.get(REQUEST_STATUS));
                int householdSize = ((Number) requestJSON.get(REQUEST_HOUSEHOLD_SIZE)).intValue();
                String streetAddress = (String) requestJSON.get(REQUEST_STREET_ADDRESS);
                boolean isDuplicate = Boolean.TRUE.equals(requestJSON.get(REQUEST_IS_DUPLICATE));
                String note = (String) requestJSON.get(REQUEST_NOTE);

                AidRequest request = new AidRequest(requestId, requester, category,
                        householdSize, streetAddress, note);
                if (requestJSON.get(REQUEST_SHELTER_ID) != null) {
                    request.setShelterId(UUID.fromString((String) requestJSON.get(REQUEST_SHELTER_ID)));
                }
                request.updateStatus(status);
                if (isDuplicate) {
                    request.markDuplicate();
                }
                LocalDateTime createdAt = parseTime((String) requestJSON.get(REQUEST_CREATED_AT));
                if (createdAt != null) {
                    request.setCreatedAt(createdAt);
                }
                request.setAssignments(loadAssignments(request,
                        (JSONArray) requestJSON.get(REQUEST_ASSIGNMENTS), userDirectory));

                requests.add(request);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return requests;
    }

    /**
     * Loads a request's task assignments from JSON.
     * Users must already be loaded, since each assignment links to a volunteer and coordinator.
     *
     * @param request the request the assignments belong to
     * @param assignmentsJSON the saved assignments
     * @param userDirectory the directory used to look up volunteers and coordinators
     * @return the loaded assignments
     */
    private static ArrayList<TaskAssignment> loadAssignments(AidRequest request,
            JSONArray assignmentsJSON, UserDirectory userDirectory) {
        ArrayList<TaskAssignment> assignments = new ArrayList<>();
        for (Object assignmentObj : assignmentsJSON) {
            JSONObject assignmentJSON = (JSONObject) assignmentObj;

            TaskAssignment assignment = new TaskAssignment(
                    UUID.fromString((String) assignmentJSON.get("taskId")),
                    request,
                    findUser(userDirectory, (String) assignmentJSON.get("volunteer"), Volunteer.class),
                    findUser(userDirectory, (String) assignmentJSON.get("coordinator"), Coordinator.class));

            assignment.restoreState(
                    parseTime((String) assignmentJSON.get("assignedAt")),
                    parseTime((String) assignmentJSON.get("acceptedAt")),
                    parseTime((String) assignmentJSON.get("completedAt")),
                    TaskStatus.valueOf((String) assignmentJSON.get("status")));
            assignment.setOffer(Boolean.TRUE.equals(assignmentJSON.get("offer")));
            assignment.setNote((String) assignmentJSON.get("note"));

            assignments.add(assignment);
        }
        return assignments;
    }

    /**
     * Looks up a user by ID and returns them only if they are the expected type.
     *
     * @param userDirectory the directory to search
     * @param idString the user's ID as a string, or null
     * @param userClass the expected user type, such as Volunteer.class
     * @return the user, or null if not found or not the expected type
     */
    private static <T extends User> T findUser(UserDirectory userDirectory, String idString,
                                               Class<T> userClass) {
        if (idString == null) {
            return null;
        }
        User user = userDirectory.getUserById(UUID.fromString(idString));
        return userClass.isInstance(user) ? userClass.cast(user) : null;
    }

    /**
     * Parses a saved time, or returns null if there is no time.
     *
     * @param text the saved time, such as 2026-10-18T14:30:00Z
     * @return the time, or null
     */
    private static LocalDateTime parseTime(String text) {
        return text == null ? null : OffsetDateTime.parse(text).toLocalDateTime();
    }

    /**
     * Loads the affected zip codes from the hurricane file.
     *
     * @return a list of affected zip codes
     */
    public static ArrayList<ZipCode> getAffectedZipCodes() {
        ArrayList<ZipCode> zipCodes = new ArrayList<ZipCode>();
        JSONObject hurricaneJSON = getHurricaneJSON();
        if (hurricaneJSON == null) {
            return zipCodes;
        }
        for (Object obj : (JSONArray) hurricaneJSON.get("affectedAreas")) {
            JSONObject areaJSON = (JSONObject) obj;
            zipCodes.add(new ZipCode((String) areaJSON.get("zipCode")));
        }
        return zipCodes;
    }

    /**
     * Loads the wind speed from the hurricane file.
     *
     * @return the wind speed, or 0 if it could not be loaded
     */
    public static int getWindSpeed() {
        JSONObject hurricaneJSON = getHurricaneJSON();
        if (hurricaneJSON == null) {
            return 0;
        }
        return ((Number) hurricaneJSON.get("windSpeed")).intValue();
    }

    /**
     * Loads the category from the hurricane file.
     *
     * @return the hurricane category, or null if it could not be loaded
     */
    public static HurricaneCategory getHurricaneCategory() {
        JSONObject hurricaneJSON = getHurricaneJSON();
        if (hurricaneJSON == null) {
            return null;
        }
        return HurricaneCategory.valueOf((String) hurricaneJSON.get("category"));
    }

    /**
     * Loads one text value from the hurricane file
     *
     * @param key the field to read
     * @return the value
     */
    public static String getHurricaneText(String key) {
        JSONObject hurricaneJSON = getHurricaneJSON();
        if (hurricaneJSON == null || hurricaneJSON.get(key) == null) {
            return "";
        }
        return hurricaneJSON.get(key).toString();
    }

    /**
     * Reads the hurricane file.
     *
     * @return the hurricane's JSON object, or null if reading failed
     */
    private static JSONObject getHurricaneJSON() {
        try (BufferedReader reader = getReaderFromFile(HURRICANE_FILE, "/data/hurricanedirectory.json")) {
            JSONParser parser = new JSONParser();
            return (JSONObject) parser.parse(reader);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static BufferedReader getReaderFromFile(String fileName, String jsonFileName){
		try {
			if(isJUnitTest()){
				InputStream inputStream = DataLoader.class.getResourceAsStream(jsonFileName);
				InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
				return new BufferedReader(inputStreamReader);
			} else {
				FileReader reader = new FileReader(fileName);
				return new BufferedReader(reader);
			}
		} catch(Exception e){
			System.out.println("Can't load");
			return null;
		}
			
	}
}