package com.urbannest.realestate.utils;

import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.models.SearchCriteria;

import java.util.Locale;

/**
 * In-memory equivalent of the parameterised property query.
 * Suburb matching is case-insensitive and allows a partial suburb name.
 * Year built is a minimum year. Area is a minimum size. Empty optional filters are ignored.
 * Bedroom count and year are ignored for land.
 */
public final class PropertyMatcher {

    private PropertyMatcher() {
    }

    public static boolean matches(Property property, SearchCriteria criteria) {
        if (property == null || criteria == null) {
            return false;
        }
        if (!equalsIgnoreCase(property.getCategory(), criteria.getCategory())) {
            return false;
        }
        if (!equalsIgnoreCase(property.getPropertyType(), criteria.getPropertyType())) {
            return false;
        }
        if (!suburbMatches(property.getSuburb(), criteria.getSuburb())) {
            return false;
        }
        if (property.getPrice() < criteria.getMinPrice() || property.getPrice() > criteria.getMaxPrice()) {
            return false;
        }
        boolean land = Categories.isLand(criteria.getPropertyType());
        if (!land && criteria.getBedrooms() != null && property.getBedrooms() != criteria.getBedrooms()) {
            return false;
        }
        if (!land && criteria.getMinYear() != null && property.getYearBuilt() < criteria.getMinYear()) {
            return false;
        }
        return criteria.getMinArea() == null || property.getArea() >= criteria.getMinArea();
    }

    static boolean suburbMatches(String propertySuburb, String filter) {
        if (filter == null || filter.trim().isEmpty()) {
            return true;
        }
        if (propertySuburb == null) {
            return false;
        }
        return propertySuburb.toLowerCase(Locale.ROOT).contains(filter.trim().toLowerCase(Locale.ROOT));
    }

    private static boolean equalsIgnoreCase(String left, String right) {
        if (left == null || right == null) {
            return false;
        }
        return left.equalsIgnoreCase(right.trim());
    }
}
