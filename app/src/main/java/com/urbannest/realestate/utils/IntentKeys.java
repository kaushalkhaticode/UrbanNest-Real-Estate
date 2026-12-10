package com.urbannest.realestate.utils;

/**
 * Keys for explicit Intent extras. Personal fields such as name, phone, email,
 * address, licence number and date of birth are intentionally absent.
 */
public final class IntentKeys {

    public static final String CUSTOMER_ID = "customer_id";
    public static final String REQUEST_ID = "request_id";
    public static final String PROPERTY_ID = "property_id";
    public static final String CATEGORY = "selected_category";
    public static final String PROPERTY_TYPE = "property_type";
    public static final String SUBURB = "suburb";
    public static final String MIN_PRICE = "min_price";
    public static final String MAX_PRICE = "max_price";
    public static final String BEDROOMS = "bedrooms";
    public static final String YEAR_BUILT = "year_built";
    public static final String AREA = "area";
    public static final String NOTES = "additional_notes";
    public static final String PRIVACY_ACK = "privacy_acknowledged";
    public static final String MARKETING = "marketing_consent";
    public static final String RESEARCH = "research_consent";
    public static final String CONSENT_TIMESTAMP = "consent_timestamp";
    public static final String POLICY_VERSION = "privacy_policy_version";
    public static final String EDIT_MODE = "edit_mode";

    private IntentKeys() {
    }
}
