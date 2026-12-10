package com.urbannest.realestate.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.io.File;

import androidx.test.core.app.ApplicationProvider;

import com.urbannest.realestate.models.ConsentRecord;
import com.urbannest.realestate.models.Customer;
import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.models.PropertyRequest;
import com.urbannest.realestate.models.SearchCriteria;
import com.urbannest.realestate.security.TestAesGcmCipher;
import com.urbannest.realestate.utils.Categories;
import com.urbannest.realestate.utils.PropertyMatcher;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class DatabaseRepositoryTest {

    private DatabaseHelper helper;
    private CustomerRepository customers;
    private PropertyRepository properties;
    private RequestRepository requests;
    private ConsentRepository consent;

    @Before
    public void setUp() {
        DatabaseHelper.resetForTests();
        Context context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(DatabaseContract.DB_NAME);
        helper = new DatabaseHelper(context);
        TestAesGcmCipher cipher = new TestAesGcmCipher();
        customers = new CustomerRepository(helper, cipher);
        properties = new PropertyRepository(helper);
        requests = new RequestRepository(helper);
        consent = new ConsentRepository(helper);
    }

    @After
    public void tearDown() {
        helper.close();
        DatabaseHelper.resetForTests();
        ApplicationProvider.getApplicationContext().deleteDatabase(DatabaseContract.DB_NAME);
    }

    @Test
    public void foreignKeysAreEnabledAndCatalogueIsSeeded() {
        try (Cursor cursor = helper.getReadableDatabase().rawQuery("PRAGMA foreign_keys", null)) {
            assertTrue(cursor.moveToFirst());
            assertEquals(1, cursor.getInt(0));
        }
        assertTrue(properties.count() >= 30);
        assertFalse(DatabaseContract.CREATE_CUSTOMERS.toLowerCase().contains("age"));
    }

    @Test
    public void customerCrudEncryptsSensitiveFieldsAndCascadesDelete() {
        Customer customer = sampleCustomer();
        ConsentRecord consentRecord = sampleConsent();
        long customerId = customers.saveWithConsent(customer, consentRecord);
        assertTrue(customerId > 0);

        String storedName = customers.rawStoredFullName(customerId);
        assertNotNull(storedName);
        assertFalse(storedName.contains("Alex"));
        assertFalse(storedName.contains("Morgan"));

        Customer loaded = customers.findById(customerId);
        assertEquals("Alex Morgan", loaded.getFullName());
        assertEquals("1990-05-15", loaded.getDateOfBirth());
        assertEquals("2026-12-10", loaded.getRegistrationDate());

        ConsentRecord latest = consent.latestForCustomer(customerId);
        assertTrue(latest.isPrivacyAcknowledged());
        assertFalse(latest.isMarketingConsent());
        assertTrue(latest.isResearchConsent());

        PropertyRequest request = new PropertyRequest();
        request.setCustomerId(customerId);
        request.setCategory(Categories.BUY);
        request.setPropertyType(Categories.HOUSE);
        request.setSuburb("Bondi");
        request.setMinPrice(2000000);
        request.setMaxPrice(3000000);
        request.setBedrooms(3);
        request.setCreatedAt("2026-12-10T10:00:00+11:00");
        long requestId = requests.save(request);
        assertTrue(requestId > 0);

        loaded.setPhone("0298765432");
        customers.updateCustomer(loaded);
        assertEquals("0298765432", customers.findById(customerId).getPhone());

        ConsentRecord withdrawn = sampleConsent();
        withdrawn.setCustomerId(customerId);
        withdrawn.setMarketingConsent(false);
        withdrawn.setResearchConsent(false);
        withdrawn.setTimestamp("2026-12-10T12:00:00+11:00");
        consent.insert(withdrawn);
        assertEquals(2, consent.countForCustomer(customerId));
        assertFalse(consent.latestForCustomer(customerId).isResearchConsent());

        customers.deleteCustomer(customerId);
        assertNull(customers.findById(customerId));
        assertNull(requests.findById(requestId));
        assertNull(consent.latestForCustomer(customerId));
        assertTrue(properties.count() >= 30);
    }

    @Test
    public void propertySearchMatchesTheInMemoryRulesIncludingAnEmptyResult() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setCategory(Categories.RENT);
        criteria.setPropertyType(Categories.HOUSE);
        criteria.setSuburb("Manly");
        criteria.setMinPrice(1000);
        criteria.setMaxPrice(1500);
        criteria.setBedrooms(3);
        List<Property> actual = properties.search(criteria);
        List<Property> expected = new ArrayList<>();
        for (Property property : properties.all()) {
            if (PropertyMatcher.matches(property, criteria)) {
                expected.add(property);
            }
        }
        assertEquals(expected.size(), actual.size());
        assertEquals("Manly House", actual.get(0).getPropertyName());

        criteria.setSuburb("No Such Suburb");
        assertTrue(properties.search(criteria).isEmpty());
    }

    @Test
    public void freshDatabaseStoresTheWholeCatalogueOnce() {
        assertEquals(PropertySeeder.catalogue().size(), properties.count());
        assertEquals(196, properties.count());
        assertEquals(66, countCategory(Categories.BUY));
        assertEquals(64, countCategory(Categories.SELL));
        assertEquals(66, countCategory(Categories.RENT));
        DatabaseHelper.ensureCatalogue(helper.getWritableDatabase());
        assertEquals(196, properties.count());
        assertTrue(duplicateNames().isEmpty());
        assertEquals(4, applicationTables().size());
    }

    @Test
    public void sqlFiltersAgreeWithTheMatcherIncludingCaseAndEmptyResults() {
        SearchCriteria[] samples = {
                sample(Categories.BUY, Categories.HOUSE, "sydney", 2_000_000, 2_300_000, null, null, null),
                sample("buy", "house", "SYDNEY", 2_000_000, 2_300_000, null, null, null),
                sample(Categories.BUY, Categories.HOUSE, "bondi", 2_000_000, 3_000_000, 3, null, null),
                sample(Categories.BUY, Categories.HOUSE, "Blacktown", 150_000, 3_000_000, null, 2015, null),
                sample(Categories.BUY, Categories.LAND, "", 150_000, 3_000_000, 5, 2020, 1100),
                sample(Categories.SELL, Categories.LAND, "darwin", 200_000, 300_000, null, null, null),
                sample(Categories.RENT, Categories.UNIT, "melbourne", 650, 750, null, null, null),
                sample(Categories.RENT, Categories.LAND, "Darwin", 250, 250, 4, 1990, null),
                sample(Categories.RENT, Categories.HOUSE, "Sydney", 500_000, 3_000_000, null, null, null),
                sample(Categories.BUY, Categories.HOUSE, "Sydney", 250, 2_000, null, null, null),
                sample(Categories.SELL, Categories.UNIT, "Zzyzx", 150_000, 3_000_000, null, null, null),
                sample(Categories.RENT, Categories.HOUSE, "gold coast", 250, 2_000, null, null, 200)
        };
        for (SearchCriteria criteria : samples) {
            List<Property> actual = properties.search(criteria);
            List<Property> expected = new ArrayList<>();
            for (Property property : properties.all()) {
                if (PropertyMatcher.matches(property, criteria)) {
                    expected.add(property);
                }
            }
            assertEquals(criteria.getSuburb() + " " + criteria.getCategory(), expected.size(), actual.size());
            for (int i = 0; i < expected.size(); i++) {
                assertEquals(expected.get(i).getPropertyName(), actual.get(i).getPropertyName());
            }
        }
        assertEquals("Sydney Grove Residence", properties.search(samples[0]).get(0).getPropertyName());
        assertTrue(properties.search(samples[8]).isEmpty());
        assertTrue(properties.search(samples[10]).isEmpty());
    }

    @Test
    public void everyCatalogueImageResolvesToALocalDrawable() {
        Context context = ApplicationProvider.getApplicationContext();
        String[] required = {
                "photo_house", "photo_unit", "photo_land", "photo_terrace", "photo_cottage",
                "photo_queenslander", "photo_hero", "photo_vision", "logo_mark"
        };
        for (String name : required) {
            int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
            assertTrue(name, id != 0);
        }
        for (Property property : properties.all()) {
            int id = context.getResources().getIdentifier(
                    property.getImageResource(), "drawable", context.getPackageName());
            assertTrue(property.getPropertyName(), id != 0);
        }
    }

    @Test
    public void existingInstallationGainsListingsWithoutLosingCustomersOrKeys() {
        helper.close();
        Context context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(DatabaseContract.DB_NAME);
        long harbourId = createVersionOneDatabase(context);

        helper = new DatabaseHelper(context);
        SQLiteDatabase opened = helper.getWritableDatabase();
        assertEquals(2, opened.getVersion());

        assertEquals("Preserved Customer", scalar(opened,
                "SELECT full_name FROM Customers WHERE customer_id=1"));
        assertEquals("1", scalar(opened, "SELECT COUNT(*) FROM ConsentRecords"));
        assertEquals(Long.toString(harbourId), scalar(opened,
                "SELECT property_id FROM PropertyRequests WHERE request_id=1"));
        assertEquals("Harbour Light House", scalar(opened,
                "SELECT property_name FROM Properties WHERE property_id=" + harbourId));
        assertEquals("Legacy Keeper Cottage", scalar(opened,
                "SELECT property_name FROM Properties WHERE property_name='Legacy Keeper Cottage'"));
        PropertyRepository upgraded = new PropertyRepository(helper);
        assertEquals(PropertySeeder.catalogue().size() + 1, upgraded.count());
        assertEquals(1, countNamed(opened, "Harbour Light House"));

        int stored = upgraded.count();
        DatabaseHelper.ensureCatalogue(opened);
        assertEquals(stored, upgraded.count());
        assertEquals("Preserved Customer", scalar(opened,
                "SELECT full_name FROM Customers WHERE customer_id=1"));
        assertEquals(4, applicationTables(opened).size());
    }

    private static SearchCriteria sample(String category, String type, String suburb, int min, int max,
                                          Integer bedrooms, Integer year, Integer area) {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setCategory(category);
        criteria.setPropertyType(type);
        criteria.setSuburb(suburb);
        criteria.setMinPrice(min);
        criteria.setMaxPrice(max);
        criteria.setBedrooms(bedrooms);
        criteria.setMinYear(year);
        criteria.setMinArea(area);
        return criteria;
    }

    private int countCategory(String category) {
        int count = 0;
        for (Property property : properties.all()) {
            if (category.equals(property.getCategory())) {
                count++;
            }
        }
        return count;
    }

    private Set<String> duplicateNames() {
        Set<String> seen = new HashSet<>();
        Set<String> duplicates = new HashSet<>();
        for (Property property : properties.all()) {
            if (!seen.add(property.getPropertyName().toLowerCase(Locale.ROOT))) {
                duplicates.add(property.getPropertyName());
            }
        }
        return duplicates;
    }

    private Set<String> applicationTables() {
        return applicationTables(helper.getReadableDatabase());
    }

    private static Set<String> applicationTables(SQLiteDatabase db) {
        Set<String> names = new HashSet<>();
        try (Cursor cursor = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table'"
                        + " AND name NOT LIKE 'sqlite_%' AND name != 'android_metadata'", null)) {
            while (cursor.moveToNext()) {
                names.add(cursor.getString(0));
            }
        }
        return names;
    }

    private static String scalar(SQLiteDatabase db, String sql) {
        try (Cursor cursor = db.rawQuery(sql, null)) {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        }
    }

    private static int countNamed(SQLiteDatabase db, String name) {
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM Properties WHERE property_name=?", new String[]{name})) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private static long createVersionOneDatabase(Context context) {
        File database = context.getDatabasePath(DatabaseContract.DB_NAME);
        File parent = database.getParentFile();
        if (parent != null && !parent.exists()) {
            assertTrue(parent.mkdirs());
        }
        SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(database, null);
        try {
            db.execSQL(DatabaseContract.CREATE_CUSTOMERS);
            db.execSQL(DatabaseContract.CREATE_PROPERTIES);
            db.execSQL(DatabaseContract.CREATE_REQUESTS);
            db.execSQL(DatabaseContract.CREATE_CONSENT);
            db.execSQL(DatabaseContract.INDEX_PROPERTIES);
            db.execSQL(DatabaseContract.INDEX_REQUESTS);
            db.execSQL(DatabaseContract.INDEX_CONSENT);
            ContentValues customer = new ContentValues();
            customer.put(DatabaseContract.Customers.FULL_NAME, "Preserved Customer");
            customer.put(DatabaseContract.Customers.PHONE, "0412000000");
            customer.put(DatabaseContract.Customers.ADDRESS, "1 Keep Street");
            customer.put(DatabaseContract.Customers.EMAIL, "keep@example.com");
            customer.put(DatabaseContract.Customers.LICENCE, "NSW1");
            customer.put(DatabaseContract.Customers.STATE, "NSW");
            customer.put(DatabaseContract.Customers.DOB, "1990-01-01");
            customer.put(DatabaseContract.Customers.REG_DATE, "2026-01-01");
            long customerId = db.insertOrThrow(DatabaseContract.Customers.TABLE, null, customer);

            ContentValues harbour = new ContentValues();
            harbour.put(DatabaseContract.Properties.NAME, "Harbour Light House");
            harbour.put(DatabaseContract.Properties.CATEGORY, Categories.BUY);
            harbour.put(DatabaseContract.Properties.TYPE, Categories.HOUSE);
            harbour.put(DatabaseContract.Properties.SUBURB, "Bondi");
            harbour.put(DatabaseContract.Properties.PRICE, 2450000);
            harbour.put(DatabaseContract.Properties.BEDROOMS, 3);
            harbour.put(DatabaseContract.Properties.YEAR, 1928);
            harbour.put(DatabaseContract.Properties.AREA, 420);
            harbour.put(DatabaseContract.Properties.IMAGE, "photo_house");
            harbour.put(DatabaseContract.Properties.DESCRIPTION, "Already stored on this device.");
            long harbourId = db.insertOrThrow(DatabaseContract.Properties.TABLE, null, harbour);

            ContentValues legacy = new ContentValues();
            legacy.put(DatabaseContract.Properties.NAME, "Legacy Keeper Cottage");
            legacy.put(DatabaseContract.Properties.CATEGORY, Categories.BUY);
            legacy.put(DatabaseContract.Properties.TYPE, Categories.HOUSE);
            legacy.put(DatabaseContract.Properties.SUBURB, "Sydney");
            legacy.put(DatabaseContract.Properties.PRICE, 500000);
            legacy.put(DatabaseContract.Properties.BEDROOMS, 2);
            legacy.put(DatabaseContract.Properties.YEAR, 1950);
            legacy.put(DatabaseContract.Properties.AREA, 200);
            legacy.put(DatabaseContract.Properties.IMAGE, "photo_house");
            legacy.put(DatabaseContract.Properties.DESCRIPTION, "A customer-era row that must stay.");
            db.insertOrThrow(DatabaseContract.Properties.TABLE, null, legacy);

            ContentValues request = new ContentValues();
            request.put(DatabaseContract.Requests.CUSTOMER_ID, customerId);
            request.put(DatabaseContract.Requests.PROPERTY_ID, harbourId);
            request.put(DatabaseContract.Requests.CATEGORY, Categories.BUY);
            request.put(DatabaseContract.Requests.TYPE, Categories.HOUSE);
            request.put(DatabaseContract.Requests.SUBURB, "Bondi");
            request.put(DatabaseContract.Requests.MIN_PRICE, 2000000);
            request.put(DatabaseContract.Requests.MAX_PRICE, 3000000);
            request.put(DatabaseContract.Requests.CREATED_AT, "2026-12-10T10:00:00+11:00");
            db.insertOrThrow(DatabaseContract.Requests.TABLE, null, request);

            ContentValues consent = new ContentValues();
            consent.put(DatabaseContract.Consent.CUSTOMER_ID, customerId);
            consent.put(DatabaseContract.Consent.ACK, 1);
            consent.put(DatabaseContract.Consent.MARKETING, 0);
            consent.put(DatabaseContract.Consent.RESEARCH, 1);
            consent.put(DatabaseContract.Consent.TIMESTAMP, "2026-12-10T10:00:00+11:00");
            consent.put(DatabaseContract.Consent.VERSION, "1.0");
            db.insertOrThrow(DatabaseContract.Consent.TABLE, null, consent);
            db.setVersion(1);
            return harbourId;
        } finally {
            db.close();
        }
    }

    private static Customer sampleCustomer() {
        Customer customer = new Customer();
        customer.setFullName("Alex Morgan");
        customer.setPhone("0412345678");
        customer.setAddress("10 Example Street, Sydney NSW");
        customer.setEmail("alex@example.com");
        customer.setLicenceNumber("NSW12345");
        customer.setRegistrationState("NSW");
        customer.setDateOfBirth("1990-05-15");
        customer.setRegistrationDate("2026-12-10");
        return customer;
    }

    private static ConsentRecord sampleConsent() {
        ConsentRecord record = new ConsentRecord();
        record.setPrivacyAcknowledged(true);
        record.setMarketingConsent(false);
        record.setResearchConsent(true);
        record.setTimestamp("2026-12-10T10:00:00+11:00");
        record.setPolicyVersion("1.0");
        return record;
    }
}
