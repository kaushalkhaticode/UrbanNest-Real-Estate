package com.urbannest.realestate.utils;

import android.content.Intent;
import android.os.Bundle;

import com.urbannest.realestate.models.SearchCriteria;

/** Reads and writes the workflow extras shared by the six activities. */
public final class IntentExtras {

    private IntentExtras() {
    }

    public static long customerId(Bundle extras) {
        return extras == null ? -1L : extras.getLong(IntentKeys.CUSTOMER_ID, -1L);
    }

    public static long requestId(Bundle extras) {
        return extras == null ? -1L : extras.getLong(IntentKeys.REQUEST_ID, -1L);
    }

    public static long propertyId(Bundle extras) {
        return extras == null ? -1L : extras.getLong(IntentKeys.PROPERTY_ID, -1L);
    }

    public static boolean editMode(Bundle extras) {
        return extras != null && extras.getBoolean(IntentKeys.EDIT_MODE, false);
    }

    public static String category(Bundle extras) {
        return extras == null ? "" : safe(extras.getString(IntentKeys.CATEGORY));
    }

    public static void putIds(Intent intent, long customerId, long requestId) {
        intent.putExtra(IntentKeys.CUSTOMER_ID, customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, requestId);
    }

    public static void putCriteria(Intent intent, SearchCriteria criteria) {
        intent.putExtra(IntentKeys.CATEGORY, criteria.getCategory());
        intent.putExtra(IntentKeys.PROPERTY_TYPE, criteria.getPropertyType());
        intent.putExtra(IntentKeys.SUBURB, criteria.getSuburb());
        intent.putExtra(IntentKeys.MIN_PRICE, criteria.getMinPrice());
        intent.putExtra(IntentKeys.MAX_PRICE, criteria.getMaxPrice());
        if (criteria.getBedrooms() != null) {
            intent.putExtra(IntentKeys.BEDROOMS, criteria.getBedrooms());
        }
        if (criteria.getMinYear() != null) {
            intent.putExtra(IntentKeys.YEAR_BUILT, criteria.getMinYear());
        }
        if (criteria.getMinArea() != null) {
            intent.putExtra(IntentKeys.AREA, criteria.getMinArea());
        }
        intent.putExtra(IntentKeys.NOTES, criteria.getNotes() == null ? "" : criteria.getNotes());
    }

    public static SearchCriteria criteria(Bundle extras) {
        if (extras == null || !extras.containsKey(IntentKeys.PROPERTY_TYPE)) {
            return null;
        }
        SearchCriteria criteria = new SearchCriteria();
        criteria.setCategory(extras.getString(IntentKeys.CATEGORY));
        criteria.setPropertyType(extras.getString(IntentKeys.PROPERTY_TYPE));
        criteria.setSuburb(extras.getString(IntentKeys.SUBURB));
        criteria.setMinPrice(extras.getInt(IntentKeys.MIN_PRICE, 0));
        criteria.setMaxPrice(extras.getInt(IntentKeys.MAX_PRICE, 0));
        if (extras.containsKey(IntentKeys.BEDROOMS)) {
            criteria.setBedrooms(extras.getInt(IntentKeys.BEDROOMS));
        }
        if (extras.containsKey(IntentKeys.YEAR_BUILT)) {
            criteria.setMinYear(extras.getInt(IntentKeys.YEAR_BUILT));
        }
        if (extras.containsKey(IntentKeys.AREA)) {
            criteria.setMinArea(extras.getInt(IntentKeys.AREA));
        }
        criteria.setNotes(extras.getString(IntentKeys.NOTES));
        return criteria;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
