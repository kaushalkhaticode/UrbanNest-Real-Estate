package com.urbannest.realestate.database;

import android.content.Context;
import android.database.Cursor;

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
import java.util.List;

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
