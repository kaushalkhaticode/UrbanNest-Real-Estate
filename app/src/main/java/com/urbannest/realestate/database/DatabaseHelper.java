package com.urbannest.realestate.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.urbannest.realestate.models.Property;

/**
 * Opens the app-private SQLite database, enforces foreign keys and seeds the catalogue.
 * Customer writes are parameterised in the repositories. This class does not log row values.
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
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.Consent.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.Requests.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.Customers.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.Properties.TABLE);
        onCreate(db);
    }

    /** onCreate is already inside a transaction, so this method does not start another one. */
    static void seed(SQLiteDatabase db) {
        for (Property property : PropertySeeder.catalogue()) {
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
            db.insert(DatabaseContract.Properties.TABLE, null, values);
        }
    }
}
