package com.model;

/**
 * Constants used for reading and writing the JSON files.
 */
public class DataConstants {

      // file names
    public static final String USER_FILE = "json/users.json";
    public static final String AID_REQUEST_FILE = "json/aidrequests.json";
    public static final String RESOURCE_FILE = "json/shelters.json";
    public static final String HURRICANE_FILE = "json/hurricanedirectory.json";

      // shelter keys
    public static final String SHELTER_ID = "resourceId";
    public static final String SHELTER_NAME = "name";
    public static final String SHELTER_CAPACITY = "capacity";
    public static final String SHELTER_OCCUPANCY = "occupancy";
    public static final String SHELTER_STATUS = "status";
    public static final String SHELTER_LAST_UPDATED = "lastUpdated";
    public static final String SHELTER_ZIP_CODE = "zipCode";
    public static final String SHELTER_STREET_ADDRESS = "streetAddress";
    public static final String SHELTER_CITY = "city";
    public static final String SHELTER_STATE = "state";
    public static final String SHELTER_LATITUDE = "latitude";
    public static final String SHELTER_LONGITUDE = "longitude";
    public static final String SHELTER_OCCUPANTS = "occupants";
    public static final String SHELTER_PETS = "pets";
    public static final String SHELTER_MEDICAL_STAFF = "medicalStaff";
    public static final String SHELTER_DOGS_ALLOWED = "dogsAllowed";

    protected static final String USER_ID = "userId";
    protected static final String USER_USERNAME = "username";
    protected static final String USER_PASSWORD = "password";
    protected static final String USER_FULL_NAME = "fullName";
    protected static final String USER_DOB = "dateOfBirth";
    protected static final String USER_ADDRESS = "homeAddress";
    protected static final String USER_EMAIL = "emailAddress";
    protected static final String USER_PHONE = "phoneNumber";
    protected static final String USER_TYPE = "type";
    protected static final String USER_ACCOUNT_STATUS = "accountStatus";
    protected static final String USER_SAFETY_STATUS = "safetyStatus";
    protected static final String USER_SHELTER_ID = "shelterId";
    protected static final String USER_SPECIALTY = "specialty";
    protected static final String USER_SKILLS = "skills";
    protected static final String USER_AVAILABLE = "available";
    protected static final String USER_DECLINED = "declinedRequests";

    // household member keys
    protected static final String MEMBER_AGE = "age";
    protected static final String MEMBER_PET_TYPE = "petType";
    protected static final String MEMBER_MEDICAL_NOTE = "medicalNote";

    // aid request keys
    protected static final String REQUEST_ID = "requestId";
    protected static final String REQUEST_REQUESTER = "requester";
    protected static final String REQUEST_CATEGORY = "category";
    protected static final String REQUEST_URGENCY = "urgency";
    protected static final String REQUEST_STATUS = "status";
    protected static final String REQUEST_HOUSEHOLD_SIZE = "householdSize";
    protected static final String REQUEST_STREET_ADDRESS = "streetAddress";
    protected static final String REQUEST_ASSIGNMENTS = "assignments";
    protected static final String REQUEST_STATUS_HISTORY = "statusHistory";
    protected static final String REQUEST_IS_DUPLICATE = "isDuplicate";
    protected static final String REQUEST_CREATED_AT = "createdAt";
    protected static final String REQUEST_NOTE = "note";
    protected static final String REQUEST_SHELTER_ID = "shelterId";

    public static boolean isJUnitTest() {  
		for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
		  if (element.getClassName().startsWith("org.junit.")) {
			return true;
		  }           
		}
		return false;
	  }
}