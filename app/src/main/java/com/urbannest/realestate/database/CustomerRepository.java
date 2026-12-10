package com.urbannest.realestate.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.urbannest.realestate.models.ConsentRecord;
import com.urbannest.realestate.models.Customer;
import com.urbannest.realestate.security.SecretCipher;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Customer CRUD. Name, phone, address, email, licence number and date of birth are encrypted
 * before they are written. Queries use placeholders only.
 */
public class CustomerRepository {

    private static final String TAG = "CustomerRepository";

    private final DatabaseHelper helper;
    private final SecretCipher cipher;
    private final ConsentRepository consentRepository;

    public CustomerRepository(Context context, SecretCipher cipher) {
        this(DatabaseHelper.getInstance(context), cipher, new ConsentRepository(DatabaseHelper.getInstance(context)));
    }

    public CustomerRepository(DatabaseHelper helper, SecretCipher cipher) {
        this(helper, cipher, new ConsentRepository(helper));
    }

    public CustomerRepository(DatabaseHelper helper, SecretCipher cipher, ConsentRepository consentRepository) {
        this.helper = helper;
        this.cipher = cipher;
        this.consentRepository = consentRepository;
    }

    /**
     * Inserts a customer and the first consent record in one transaction.
     * If the email already exists, that customer is updated instead of duplicated.
     */
    public long saveWithConsent(Customer customer, ConsentRecord consent) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            Customer existing = findByEmail(customer.getEmail());
            long id;
            if (existing != null && (customer.getId() <= 0 || existing.getId() == customer.getId())) {
                customer.setId(existing.getId());
                if (customer.getRegistrationDate() == null || customer.getRegistrationDate().isEmpty()) {
                    customer.setRegistrationDate(existing.getRegistrationDate());
                }
                update(db, customer);
                id = customer.getId();
            } else if (customer.getId() > 0) {
                update(db, customer);
                id = customer.getId();
            } else {
                id = insert(db, customer);
                customer.setId(id);
            }
            consent.setCustomerId(id);
            long consentId = consentRepository.insert(db, consent);
            if (id <= 0 || consentId <= 0) {
                throw new IllegalStateException("Save failed");
            }
            db.setTransactionSuccessful();
            return id;
        } catch (RuntimeException ex) {
            Log.e(TAG, "Customer save failed: " + ex.getClass().getSimpleName());
            throw ex;
        } finally {
            db.endTransaction();
        }
    }

    public void updateCustomer(Customer customer) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            update(db, customer);
            db.setTransactionSuccessful();
        } catch (RuntimeException ex) {
            Log.e(TAG, "Customer update failed: " + ex.getClass().getSimpleName());
            throw ex;
        } finally {
            db.endTransaction();
        }
    }

    public Customer findById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseContract.Customers.TABLE
                + " WHERE " + DatabaseContract.Customers.ID + "=?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{Long.toString(id)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return map(cursor);
        }
    }

    public Customer findByEmail(String email) {
        if (email == null) {
            return null;
        }
        String needle = email.trim().toLowerCase(Locale.ROOT);
        for (Customer customer : all()) {
            if (customer.getEmail() != null && customer.getEmail().trim().toLowerCase(Locale.ROOT).equals(needle)) {
                return customer;
            }
        }
        return null;
    }

    public int count() {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseContract.Customers.TABLE, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    /**
     * Deletes the customer. Consent records and property requests are removed in the same
     * transaction, and foreign-key cascade is enabled as a second safeguard.
     */
    public void deleteCustomer(long customerId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            String[] args = new String[]{Long.toString(customerId)};
            db.delete(DatabaseContract.Consent.TABLE, DatabaseContract.Consent.CUSTOMER_ID + "=?", args);
            db.delete(DatabaseContract.Requests.TABLE, DatabaseContract.Requests.CUSTOMER_ID + "=?", args);
            db.delete(DatabaseContract.Customers.TABLE, DatabaseContract.Customers.ID + "=?", args);
            db.setTransactionSuccessful();
        } catch (RuntimeException ex) {
            Log.e(TAG, "Customer delete failed: " + ex.getClass().getSimpleName());
            throw ex;
        } finally {
            db.endTransaction();
        }
    }

    public String rawStoredFullName(long customerId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseContract.Customers.FULL_NAME + " FROM " + DatabaseContract.Customers.TABLE
                        + " WHERE " + DatabaseContract.Customers.ID + "=?",
                new String[]{Long.toString(customerId)})) {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        }
    }

    private long insert(SQLiteDatabase db, Customer customer) {
        return db.insert(DatabaseContract.Customers.TABLE, null, values(customer));
    }

    private void update(SQLiteDatabase db, Customer customer) {
        db.update(DatabaseContract.Customers.TABLE, values(customer),
                DatabaseContract.Customers.ID + "=?",
                new String[]{Long.toString(customer.getId())});
    }

    private ContentValues values(Customer customer) {
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.Customers.FULL_NAME, cipher.encrypt(customer.getFullName()));
        values.put(DatabaseContract.Customers.PHONE, cipher.encrypt(customer.getPhone()));
        values.put(DatabaseContract.Customers.ADDRESS, cipher.encrypt(customer.getAddress()));
        values.put(DatabaseContract.Customers.EMAIL, cipher.encrypt(customer.getEmail()));
        values.put(DatabaseContract.Customers.LICENCE, cipher.encrypt(customer.getLicenceNumber()));
        values.put(DatabaseContract.Customers.STATE, customer.getRegistrationState());
        values.put(DatabaseContract.Customers.DOB, cipher.encrypt(customer.getDateOfBirth()));
        values.put(DatabaseContract.Customers.REG_DATE, customer.getRegistrationDate());
        return values;
    }

    private List<Customer> all() {
        List<Customer> customers = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseContract.Customers.TABLE, null)) {
            while (cursor.moveToNext()) {
                customers.add(map(cursor));
            }
        }
        return customers;
    }

    private Customer map(Cursor cursor) {
        Customer customer = new Customer();
        customer.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.Customers.ID)));
        customer.setFullName(cipher.decrypt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Customers.FULL_NAME))));
        customer.setPhone(cipher.decrypt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Customers.PHONE))));
        customer.setAddress(cipher.decrypt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Customers.ADDRESS))));
        customer.setEmail(cipher.decrypt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Customers.EMAIL))));
        customer.setLicenceNumber(cipher.decrypt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Customers.LICENCE))));
        customer.setRegistrationState(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Customers.STATE)));
        customer.setDateOfBirth(cipher.decrypt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Customers.DOB))));
        customer.setRegistrationDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Customers.REG_DATE)));
        return customer;
    }
}
