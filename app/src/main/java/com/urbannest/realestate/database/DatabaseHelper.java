package com.urbannest.realestate.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.urbannest.realestate.models.Property;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Opens the app-private SQLite database, enforces foreign keys and seeds the catalogue.
 * Customer writes are parameterised in the repositories. This class does not log row values.
 *
 * Catalogue rows are inserted by name when the database is created, upgraded or opened.
 * Existing customers, consent records, property requests and property primary keys are kept.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static DatabaseHelper instance;

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DatabaseContract.DB_NAME, null, DatabaseContract.DB_VERSION);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context);
        }
        return instance;
    }

    public static synchronized void resetForTests() {
        if (instance != null) {
            instance.close();
            instance = null;
        }
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(DatabaseContract.CREATE_CUSTOMERS);
        db.execSQL(DatabaseContract.CREATE_PROPERTIES);
        db.execSQL(DatabaseContract.CREATE_REQUESTS);
        db.execSQL(DatabaseContract.CREATE_CONSENT);
        db.execSQL(DatabaseContract.INDEX_PROPERTIES);
        db.execSQL(DatabaseContract.INDEX_REQUESTS);
        db.execSQL(DatabaseContract.INDEX_CONSENT);
        ensureCatalogue(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 2 does not change columns. Missing catalogue names are inserted in onOpen.
        // Tables are not dropped, so customer, request and consent rows keep their keys.
        if (oldVersion < 2) {
            ensureCatalogue(db);
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            ensureCatalogue(db);
        }
    }

    /**
     * Inserts catalogue properties whose names are not already stored.
     * Safe to call more than once. When a transaction is already open, this joins it.
     */
    static void ensureCatalogue(SQLiteDatabase db) {
        if (db.inTransaction()) {
            insertMissing(db);
            return;
        }
        db.beginTransaction();
        try {
            insertMissing(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private static void insertMissing(SQLiteDatabase db) {
        Set<String> existing = new HashSet<>();
        try (Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseContract.Properties.NAME + " FROM " + DatabaseContract.Properties.TABLE,
                null)) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(0);
                if (name != null) {
                    existing.add(name.toLowerCase(Locale.ROOT));
                }
            }
        }
        for (Property property : PropertySeeder.catalogue()) {
            if (!existing.add(property.getPropertyName().toLowerCase(Locale.ROOT))) {
                continue;
            }
            ContentValues values = new ContentValues();
            values.put(DatabaseContract.Properties.NAME, property.getPropertyName());
            values.put(DatabaseContract.Properties.CATEGORY, property.getCategory());
            values.put(DatabaseContract.Properties.TYPE, property.getPropertyType());
            values.put(DatabaseContract.Properties.SUBURB, property.getSuburb());
            values.put(DatabaseContract.Properties.PRICE, property.getPrice());
            values.put(DatabaseContract.Properties.BEDROOMS, property.getBedrooms());
            values.put(DatabaseContract.Properties.YEAR, property.getYearBuilt());
            values.put(DatabaseContract.Properties.AREA, property.getArea());
            values.put(DatabaseContract.Properties.IMAGE, property.getImageResource());
            values.put(DatabaseContract.Properties.DESCRIPTION, property.getDescription());
            db.insertOrThrow(DatabaseContract.Properties.TABLE, null, values);
        }
    }
}
