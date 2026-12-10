package com.urbannest.realestate.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.urbannest.realestate.models.ConsentRecord;

/** Appends consent history. The latest row for a customer is the current choice. */
public class ConsentRepository {

    private final DatabaseHelper helper;

    public ConsentRepository(Context context) {
        this(DatabaseHelper.getInstance(context));
    }

    public ConsentRepository(DatabaseHelper helper) {
        this.helper = helper;
    }

    public long insert(ConsentRecord record) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return insert(db, record);
    }

    public long insert(SQLiteDatabase db, ConsentRecord record) {
        if (!record.isPrivacyAcknowledged()) {
            throw new IllegalArgumentException("Privacy acknowledgement is required");
        }
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.Consent.CUSTOMER_ID, record.getCustomerId());
        values.put(DatabaseContract.Consent.ACK, 1);
        values.put(DatabaseContract.Consent.MARKETING, record.isMarketingConsent() ? 1 : 0);
        values.put(DatabaseContract.Consent.RESEARCH, record.isResearchConsent() ? 1 : 0);
        values.put(DatabaseContract.Consent.TIMESTAMP, record.getTimestamp());
        values.put(DatabaseContract.Consent.VERSION, record.getPolicyVersion());
        return db.insert(DatabaseContract.Consent.TABLE, null, values);
    }

    public ConsentRecord latestForCustomer(long customerId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseContract.Consent.TABLE
                + " WHERE " + DatabaseContract.Consent.CUSTOMER_ID + "=? ORDER BY "
                + DatabaseContract.Consent.ID + " DESC LIMIT 1";
        try (Cursor cursor = db.rawQuery(sql, new String[]{Long.toString(customerId)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return map(cursor);
        }
    }

    public int countForCustomer(long customerId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseContract.Consent.TABLE
                        + " WHERE " + DatabaseContract.Consent.CUSTOMER_ID + "=?",
                new String[]{Long.toString(customerId)})) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private ConsentRecord map(Cursor cursor) {
        ConsentRecord record = new ConsentRecord();
        record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.Consent.ID)));
        record.setCustomerId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.Consent.CUSTOMER_ID)));
        record.setPrivacyAcknowledged(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.Consent.ACK)) == 1);
        record.setMarketingConsent(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.Consent.MARKETING)) == 1);
        record.setResearchConsent(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.Consent.RESEARCH)) == 1);
        record.setTimestamp(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Consent.TIMESTAMP)));
        record.setPolicyVersion(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Consent.VERSION)));
        return record;
    }
}
