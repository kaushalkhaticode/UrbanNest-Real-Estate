package com.urbannest.realestate.models;

/**
 * In-memory copy of an unfinished screen so Back and Next can restore what the
 * customer typed during this process. Persisted customer records live in SQLite.
 * Java strings cannot be overwritten in place; {@link #clearAll()} drops the references.
 */
public class FormDraft {

    public long customerId = -1L;
    public long requestId = -1L;
    public long propertyId = -1L;

    public boolean hasConsent;
    public boolean privacyAcknowledged;
    public boolean marketingConsent;
    public boolean researchConsent;
    public String consentTimestamp = "";

    public boolean hasProfile;
    public String fullName = "";
    public String phone = "";
    public String address = "";
    public String email = "";
    public String licenceNumber = "";
    public String registrationState = "";
    public String dateOfBirth = "";
    public String registrationDate = "";

    public boolean hasCategory;
    public String category = "";

    public boolean hasCriteria;
    public String propertyType = "";
    public String suburb = "";
    public String minPrice = "";
    public String maxPrice = "";
    public String bedrooms = "";
    public String yearBuilt = "";
    public String area = "";
    public String notes = "";

    public void clearProfileFields() {
        hasProfile = false;
        fullName = "";
        phone = "";
        address = "";
        email = "";
        licenceNumber = "";
        registrationState = "";
        dateOfBirth = "";
        registrationDate = "";
    }

    public void clearCriteriaFields() {
        hasCriteria = false;
        propertyType = "";
        suburb = "";
        minPrice = "";
        maxPrice = "";
        bedrooms = "";
        yearBuilt = "";
        area = "";
        notes = "";
    }

    public void clearAll() {
        customerId = -1L;
        requestId = -1L;
        propertyId = -1L;
        hasConsent = false;
        privacyAcknowledged = false;
        marketingConsent = false;
        researchConsent = false;
        consentTimestamp = "";
        hasCategory = false;
        category = "";
        clearProfileFields();
        clearCriteriaFields();
    }
}
