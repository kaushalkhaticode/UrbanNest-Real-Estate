package com.urbannest.realestate.database;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.urbannest.realestate.models.ConsentRecord;
import com.urbannest.realestate.models.Customer;
import com.urbannest.realestate.models.PropertyRequest;
import com.urbannest.realestate.models.SearchCriteria;
import com.urbannest.realestate.security.CryptoManager;
import com.urbannest.realestate.utils.Categories;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DatabaseInstrumentedTest {

    private Context context;
    private CustomerRepository customers;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        DatabaseHelper.resetForTests();
        context.deleteDatabase(DatabaseContract.DB_NAME);
        customers = new CustomerRepository(context, new CryptoManager());
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetForTests();
        context.deleteDatabase(DatabaseContract.DB_NAME);
    }

    @Test
    public void keystoreRoundTripAndCascadeDelete() {
        Customer customer = new Customer();
        customer.setFullName("Casey Nguyen");
        customer.setPhone("0411111222");
        customer.setAddress("2 Sample Road, Melbourne VIC");
        customer.setEmail("casey@example.com");
        customer.setLicenceNumber("VIC998877");
        customer.setRegistrationState("VIC");
        customer.setDateOfBirth("1988-01-20");
        customer.setRegistrationDate("2026-12-10");
        ConsentRecord consent = new ConsentRecord();
        consent.setPrivacyAcknowledged(true);
        consent.setMarketingConsent(true);
        consent.setResearchConsent(false);
        consent.setTimestamp("2026-12-10T09:00:00+11:00");
        consent.setPolicyVersion("1.0");
        long id = customers.saveWithConsent(customer, consent);
        assertFalse(customers.rawStoredFullName(id).contains("Casey"));
        assertEquals("Casey Nguyen", customers.findById(id).getFullName());

        PropertyRepository properties = new PropertyRepository(context);
        assertTrue(properties.count() >= 150);
        SearchCriteria criteria = new SearchCriteria();
        criteria.setCategory(Categories.BUY);
        criteria.setPropertyType(Categories.HOUSE);
        criteria.setSuburb("Parramatta");
        criteria.setMinPrice(1);
        criteria.setMaxPrice(5000000);
        assertFalse(properties.search(criteria).isEmpty());

        RequestRepository requests = new RequestRepository(context);
        PropertyRequest request = new PropertyRequest();
        request.setCustomerId(id);
        request.setCategory(Categories.BUY);
        request.setPropertyType(Categories.HOUSE);
        request.setSuburb("Parramatta");
        request.setMinPrice(1);
        request.setMaxPrice(5000000);
        request.setCreatedAt("2026-12-10T09:00:00+11:00");
        long requestId = requests.save(request);

        customers.deleteCustomer(id);
        assertNull(customers.findById(id));
        assertNull(requests.findById(requestId));
        assertTrue(properties.count() >= 150);
    }
}
