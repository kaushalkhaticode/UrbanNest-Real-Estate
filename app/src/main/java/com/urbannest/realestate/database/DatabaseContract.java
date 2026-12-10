package com.urbannest.realestate.database;

/** Schema for the private UrbanNest database. Age is intentionally not a column. */
public final class DatabaseContract {

    public static final String DB_NAME = "urbannest.db";
    /** Version 2 keeps the four tables and fills in any catalogue rows that are not already stored. */
    public static final int DB_VERSION = 2;

    public static final String CREATE_CUSTOMERS =
            "CREATE TABLE Customers ("
                    + "customer_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "full_name TEXT NOT NULL,"
                    + "phone TEXT NOT NULL,"
                    + "address TEXT NOT NULL,"
                    + "email TEXT NOT NULL,"
                    + "licence_number TEXT NOT NULL,"
                    + "registration_state TEXT NOT NULL,"
                    + "date_of_birth TEXT NOT NULL,"
                    + "registration_date TEXT NOT NULL"
                    + ")";

    public static final String CREATE_PROPERTIES =
            "CREATE TABLE Properties ("
                    + "property_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "property_name TEXT NOT NULL,"
                    + "category TEXT NOT NULL CHECK (category IN ('Buy','Sell','Rent')),"
                    + "property_type TEXT NOT NULL CHECK (property_type IN ('House','Unit/Apartment','Land')),"
                    + "suburb TEXT NOT NULL,"
                    + "price INTEGER NOT NULL CHECK (price >= 0),"
                    + "bedrooms INTEGER NOT NULL CHECK (bedrooms >= 0),"
                    + "year_built INTEGER NOT NULL,"
                    + "area INTEGER NOT NULL CHECK (area > 0),"
                    + "image_resource TEXT NOT NULL,"
                    + "description TEXT NOT NULL"
                    + ")";

    public static final String CREATE_REQUESTS =
            "CREATE TABLE PropertyRequests ("
                    + "request_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "customer_id INTEGER NOT NULL,"
                    + "property_id INTEGER,"
                    + "selected_category TEXT NOT NULL,"
                    + "property_type TEXT NOT NULL,"
                    + "suburb TEXT NOT NULL,"
                    + "min_price INTEGER NOT NULL,"
                    + "max_price INTEGER NOT NULL,"
                    + "bedrooms INTEGER,"
                    + "year_built INTEGER,"
                    + "area INTEGER,"
                    + "additional_notes TEXT,"
                    + "created_at TEXT NOT NULL,"
                    + "FOREIGN KEY(customer_id) REFERENCES Customers(customer_id) ON DELETE CASCADE,"
                    + "FOREIGN KEY(property_id) REFERENCES Properties(property_id) ON DELETE RESTRICT,"
                    + "CHECK (min_price <= max_price)"
                    + ")";

    public static final String CREATE_CONSENT =
            "CREATE TABLE ConsentRecords ("
                    + "consent_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "customer_id INTEGER NOT NULL,"
                    + "privacy_acknowledged INTEGER NOT NULL CHECK (privacy_acknowledged = 1),"
                    + "marketing_consent INTEGER NOT NULL CHECK (marketing_consent IN (0,1)),"
                    + "research_consent INTEGER NOT NULL CHECK (research_consent IN (0,1)),"
                    + "consent_timestamp TEXT NOT NULL,"
                    + "privacy_policy_version TEXT NOT NULL,"
                    + "FOREIGN KEY(customer_id) REFERENCES Customers(customer_id) ON DELETE CASCADE"
                    + ")";

    public static final String INDEX_PROPERTIES =
            "CREATE INDEX idx_properties_search ON Properties(category, property_type, price)";
    public static final String INDEX_REQUESTS =
            "CREATE INDEX idx_requests_customer ON PropertyRequests(customer_id)";
    public static final String INDEX_CONSENT =
            "CREATE INDEX idx_consent_customer ON ConsentRecords(customer_id)";

    private DatabaseContract() {
    }

    public static final class Customers {
        public static final String TABLE = "Customers";
        public static final String ID = "customer_id";
        public static final String FULL_NAME = "full_name";
        public static final String PHONE = "phone";
        public static final String ADDRESS = "address";
        public static final String EMAIL = "email";
        public static final String LICENCE = "licence_number";
        public static final String STATE = "registration_state";
        public static final String DOB = "date_of_birth";
        public static final String REG_DATE = "registration_date";

        private Customers() {
        }
    }

    public static final class Properties {
        public static final String TABLE = "Properties";
        public static final String ID = "property_id";
        public static final String NAME = "property_name";
        public static final String CATEGORY = "category";
        public static final String TYPE = "property_type";
        public static final String SUBURB = "suburb";
        public static final String PRICE = "price";
        public static final String BEDROOMS = "bedrooms";
        public static final String YEAR = "year_built";
        public static final String AREA = "area";
        public static final String IMAGE = "image_resource";
        public static final String DESCRIPTION = "description";

        private Properties() {
        }
    }

    public static final class Requests {
        public static final String TABLE = "PropertyRequests";
        public static final String ID = "request_id";
        public static final String CUSTOMER_ID = "customer_id";
        public static final String PROPERTY_ID = "property_id";
        public static final String CATEGORY = "selected_category";
        public static final String TYPE = "property_type";
        public static final String SUBURB = "suburb";
        public static final String MIN_PRICE = "min_price";
        public static final String MAX_PRICE = "max_price";
        public static final String BEDROOMS = "bedrooms";
        public static final String YEAR = "year_built";
        public static final String AREA = "area";
        public static final String NOTES = "additional_notes";
        public static final String CREATED_AT = "created_at";

        private Requests() {
        }
    }

    public static final class Consent {
        public static final String TABLE = "ConsentRecords";
        public static final String ID = "consent_id";
        public static final String CUSTOMER_ID = "customer_id";
        public static final String ACK = "privacy_acknowledged";
        public static final String MARKETING = "marketing_consent";
        public static final String RESEARCH = "research_consent";
        public static final String TIMESTAMP = "consent_timestamp";
        public static final String VERSION = "privacy_policy_version";

        private Consent() {
        }
    }
}
