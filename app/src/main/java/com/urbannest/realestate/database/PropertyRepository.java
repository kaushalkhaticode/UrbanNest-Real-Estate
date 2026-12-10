package com.urbannest.realestate.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.models.SearchCriteria;
import com.urbannest.realestate.utils.Categories;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Parameterised catalogue queries. User text is never concatenated into SQL. */
public class PropertyRepository {

    private static final String TAG = "PropertyRepository";

    private final DatabaseHelper helper;

    public PropertyRepository(Context context) {
        this(DatabaseHelper.getInstance(context));
    }

    public PropertyRepository(DatabaseHelper helper) {
        this.helper = helper;
    }

    public List<Property> search(SearchCriteria criteria) {
        // Rent prices are weekly AUD amounts. Buy and Sell prices are total sale amounts.
        // Category is part of the predicate, so a weekly range cannot match a sale listing.
        StringBuilder sql = new StringBuilder("SELECT * FROM ")
                .append(DatabaseContract.Properties.TABLE)
                .append(" WHERE LOWER(").append(DatabaseContract.Properties.CATEGORY).append(")=LOWER(TRIM(?))")
                .append(" AND LOWER(").append(DatabaseContract.Properties.TYPE).append(")=LOWER(TRIM(?))")
                .append(" AND ").append(DatabaseContract.Properties.PRICE).append(">=?")
                .append(" AND ").append(DatabaseContract.Properties.PRICE).append("<=?");
        List<String> args = new ArrayList<>();
        args.add(criteria.getCategory());
        args.add(criteria.getPropertyType());
        args.add(Integer.toString(criteria.getMinPrice()));
        args.add(Integer.toString(criteria.getMaxPrice()));

        if (criteria.getSuburb() != null && !criteria.getSuburb().trim().isEmpty()) {
            sql.append(" AND LOWER(").append(DatabaseContract.Properties.SUBURB).append(") LIKE ? ESCAPE '\\'");
            args.add("%" + escapeLike(criteria.getSuburb().trim().toLowerCase(Locale.ROOT)) + "%");
        }
        boolean land = Categories.isLand(criteria.getPropertyType());
        if (!land && criteria.getBedrooms() != null) {
            sql.append(" AND ").append(DatabaseContract.Properties.BEDROOMS).append("=?");
            args.add(Integer.toString(criteria.getBedrooms()));
        }
        if (!land && criteria.getMinYear() != null) {
            sql.append(" AND ").append(DatabaseContract.Properties.YEAR).append(">=?");
            args.add(Integer.toString(criteria.getMinYear()));
        }
        if (criteria.getMinArea() != null) {
            sql.append(" AND ").append(DatabaseContract.Properties.AREA).append(">=?");
            args.add(Integer.toString(criteria.getMinArea()));
        }
        sql.append(" ORDER BY ").append(DatabaseContract.Properties.PRICE).append(" ASC");

        List<Property> properties = new ArrayList<>();
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (cursor.moveToNext()) {
                properties.add(map(cursor));
            }
        } catch (RuntimeException ex) {
            Log.e(TAG, "Property search failed: " + ex.getClass().getSimpleName());
            throw ex;
        }
        return properties;
    }

    public List<Property> all() {
        List<Property> properties = new ArrayList<>();
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + DatabaseContract.Properties.TABLE + " ORDER BY "
                        + DatabaseContract.Properties.ID + " ASC", null)) {
            while (cursor.moveToNext()) {
                properties.add(map(cursor));
            }
        }
        return properties;
    }

    public Property findById(long id) {
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + DatabaseContract.Properties.TABLE + " WHERE "
                        + DatabaseContract.Properties.ID + "=?",
                new String[]{Long.toString(id)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return map(cursor);
        }
    }

    public int count() {
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseContract.Properties.TABLE, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private Property map(Cursor cursor) {
        Property property = new Property();
        property.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.ID)));
        property.setPropertyName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.NAME)));
        property.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.CATEGORY)));
        property.setPropertyType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.TYPE)));
        property.setSuburb(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.SUBURB)));
        property.setPrice(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.PRICE)));
        property.setBedrooms(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.BEDROOMS)));
        property.setYearBuilt(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.YEAR)));
        property.setArea(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.AREA)));
        property.setImageResource(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.IMAGE)));
        property.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.Properties.DESCRIPTION)));
        return property;
    }
}
