package com.urbannest.realestate.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.urbannest.realestate.models.PropertyRequest;

/** Stores the customer's property request. Property id stays null until a listing is chosen. */
public class RequestRepository {

    private static final String TAG = "RequestRepository";

    private final DatabaseHelper helper;

    public RequestRepository(Context context) {
        this(DatabaseHelper.getInstance(context));
    }

    public RequestRepository(DatabaseHelper helper) {
        this.helper = helper;
    }

    public long save(PropertyRequest request) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            long id;
            if (request.getId() > 0) {
                db.update(DatabaseContract.Requests.TABLE, values(request, false),
                        DatabaseContract.Requests.ID + "=?",
                        new String[]{Long.toString(request.getId())});
                id = request.getId();
            } else {
                id = db.insert(DatabaseContract.Requests.TABLE, null, values(request, true));
                request.setId(id);
            }
            if (id <= 0) {
                throw new IllegalStateException("Request save failed");
            }
            db.setTransactionSuccessful();
            return id;
        } catch (RuntimeException ex) {
            Log.e(TAG, "Request save failed: " + ex.getClass().getSimpleName());
            throw ex;
        } finally {
            db.endTransaction();
        }
    }

    public void clearProperty(long requestId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.putNull(DatabaseContract.Requests.PROPERTY_ID);
        db.update(DatabaseContract.Requests.TABLE, values,
                DatabaseContract.Requests.ID + "=?",
                new String[]{Long.toString(requestId)});
    }

    public PropertyRequest findById(long id) {
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + DatabaseContract.Requests.TABLE + " WHERE "
                        + DatabaseContract.Requests.ID + "=?",
                new String[]{Long.toString(id)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return map(cursor);
        }
    }

    public PropertyRequest latestForCustomer(long customerId) {
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + DatabaseContract.Requests.TABLE + " WHERE "
                        + DatabaseContract.Requests.CUSTOMER_ID + "=? ORDER BY "
                        + DatabaseContract.Requests.ID + " DESC LIMIT 1",
                new String[]{Long.toString(customerId)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return map(cursor);
        }
    }

    public int countForCustomer(long customerId) {
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseContract.Requests.TABLE + " WHERE "
                        + DatabaseContract.Requests.CUSTOMER_ID + "=?",
                new String[]{Long.toString(customerId)})) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private ContentValues values(PropertyRequest request, boolean includeCreatedAt) {
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.Requests.CUSTOMER_ID, request.getCustomerId());
        if (request.getPropertyId() > 0) {
            values.put(DatabaseContract.Requests.PROPERTY_ID, request.getPropertyId());
        } else {
            values.putNull(DatabaseContract.Requests.PROPERTY_ID);
        }
        values.put(DatabaseContract.Requests.CATEGORY, request.getCategory());
        values.put(DatabaseContract.Requests.TYPE, request.getPropertyType());
        values.put(DatabaseContract.Requests.SUBURB, request.getSuburb());
        values.put(DatabaseContract.Requests.MIN_PRICE, request.getMinPrice());
        values.put(DatabaseContract.Requests.MAX_PRICE, request.getMaxPrice());
        if (request.getBedrooms() == null) {
            values.putNull(DatabaseContract.Requests.BEDROOMS);
        } else {
            values.put(DatabaseContract.Requests.BEDROOMS, request.getBedrooms());
        }
        if (request.getYearBuilt() == null) {
            values.putNull(DatabaseContract.Requests.YEAR);
        } else {
            values.put(DatabaseContract.Requests.YEAR, request.getYearBuilt());
        }
        if (request.getArea() == null) {
            values.putNull(DatabaseContract.Requests.AREA);
        } else {
            values.put(DatabaseContract.Requests.AREA, request.getArea());
        }
        values.put(DatabaseContract.Requests.NOTES, request.getNotes() == null ? "" : request.getNotes());
        if (includeCreatedAt) {
            values.put(DatabaseContract.Requests.CREATED_AT, request.getCreatedAt());
        }
        return values;
    }

    private PropertyRequest map(Cursor cursor) {
        PropertyRequest request = new PropertyRequest();
        request.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.Requests.ID)));
        request.setCustomerId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.Requests.CUSTOMER_ID)));
        int propertyIndex = cursor.getColumnIndexOrThrow(DatabaseContract.Requests.PROPERTY_ID);
        request.setPropertyId(cursor.isNull(propertyIndex) ? -1L : cursor.getLong(propertyIndex));
        request.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Requests.CATEGORY)));
        request.setPropertyType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Requests.TYPE)));
        request.setSuburb(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Requests.SUBURB)));
        request.setMinPrice(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.Requests.MIN_PRICE)));
        request.setMaxPrice(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.Requests.MAX_PRICE)));
        request.setBedrooms(readNullableInt(cursor, DatabaseContract.Requests.BEDROOMS));
        request.setYearBuilt(readNullableInt(cursor, DatabaseContract.Requests.YEAR));
        request.setArea(readNullableInt(cursor, DatabaseContract.Requests.AREA));
        request.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Requests.NOTES)));
        request.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Requests.CREATED_AT)));
        return request;
    }

    private Integer readNullableInt(Cursor cursor, String column) {
        int index = cursor.getColumnIndexOrThrow(column);
        return cursor.isNull(index) ? null : cursor.getInt(index);
    }
}
