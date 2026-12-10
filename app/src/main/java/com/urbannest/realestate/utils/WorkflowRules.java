package com.urbannest.realestate.utils;

import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.models.SearchCriteria;

public final class WorkflowRules {

    private WorkflowRules() {
    }

    public static boolean canLeaveWelcome(boolean privacyAcknowledged) {
        return privacyAcknowledged;
    }

    public static boolean canLeaveCategory(String category) {
        return Categories.isCategory(category);
    }

    public static boolean canLeaveListings(long propertyId) {
        return propertyId > 0;
    }

    public static boolean bedroomsEnabled(String propertyType) {
        return propertyType != null && !Categories.LAND.equals(propertyType);
    }

    public static boolean yearBuiltEnabled(String propertyType) {
        return bedroomsEnabled(propertyType);
    }

    public static boolean shouldClearProperty(SearchCriteria previous, SearchCriteria updated, Property selected) {
        if (updated == null) {
            return false;
        }
        if (previous != null && previous.sameFilters(updated)) {
            return false;
        }
        return selected != null && !PropertyMatcher.matches(selected, updated);
    }
}
