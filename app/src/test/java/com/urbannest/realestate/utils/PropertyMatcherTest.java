package com.urbannest.realestate.utils;

import com.urbannest.realestate.database.PropertySeeder;
import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.models.SearchCriteria;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PropertyMatcherTest {

    @Test
    public void catalogueCoversCategoriesTypesAndThirtyRecords() {
        List<Property> catalogue = PropertySeeder.catalogue();
        assertTrue(catalogue.size() >= 150);
        assertTrue(count(catalogue, Categories.BUY) >= 50);
        assertTrue(count(catalogue, Categories.SELL) >= 50);
        assertTrue(count(catalogue, Categories.RENT) >= 50);
    }

    @Test
    public void filtersByCategoryTypeSuburbPriceAndBedrooms() {
        SearchCriteria criteria = base(Categories.BUY, Categories.HOUSE, "Bondi");
        criteria.setMinPrice(2000000);
        criteria.setMaxPrice(3000000);
        criteria.setBedrooms(3);
        List<Property> matches = filter(criteria);
        assertEquals(1, matches.size());
        assertEquals("Harbour Light House", matches.get(0).getPropertyName());
    }

    @Test
    public void invalidOrUnknownSuburbReturnsNoProperties() {
        SearchCriteria criteria = base(Categories.BUY, Categories.HOUSE, "Zzyzx");
        criteria.setMinPrice(1);
        criteria.setMaxPrice(5000000);
        assertTrue(filter(criteria).isEmpty());
    }

    @Test
    public void landIgnoresBedroomAndYearFilters() {
        SearchCriteria criteria = base(Categories.BUY, Categories.LAND, "Glenelg");
        criteria.setMinPrice(1);
        criteria.setMaxPrice(1000000);
        criteria.setBedrooms(3);
        criteria.setMinYear(2000);
        List<Property> matches = filter(criteria);
        assertEquals(1, matches.size());
        assertEquals("Glenelg Coastal Block", matches.get(0).getPropertyName());
    }

    @Test
    public void rentPricesAreWeeklyAmounts() {
        SearchCriteria criteria = base(Categories.RENT, Categories.UNIT, "Bondi");
        criteria.setMinPrice(900);
        criteria.setMaxPrice(1000);
        criteria.setBedrooms(2);
        List<Property> matches = filter(criteria);
        assertEquals(1, matches.size());
        assertTrue(matches.get(0).getPrice() < 5000);
    }

    @Test
    public void categorySelectionAndPropertySelectionRules() {
        assertFalse(WorkflowRules.canLeaveWelcome(false));
        assertTrue(WorkflowRules.canLeaveWelcome(true));
        assertFalse(WorkflowRules.canLeaveCategory(null));
        assertTrue(WorkflowRules.canLeaveCategory(Categories.SELL));
        assertFalse(WorkflowRules.canLeaveListings(-1));
        assertTrue(WorkflowRules.canLeaveListings(4));
        assertFalse(WorkflowRules.bedroomsEnabled(Categories.LAND));
        assertTrue(WorkflowRules.yearBuiltEnabled(Categories.HOUSE));
    }

    private static SearchCriteria base(String category, String type, String suburb) {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setCategory(category);
        criteria.setPropertyType(type);
        criteria.setSuburb(suburb);
        return criteria;
    }

    private static List<Property> filter(SearchCriteria criteria) {
        List<Property> matches = new ArrayList<>();
        for (Property property : PropertySeeder.catalogue()) {
            if (PropertyMatcher.matches(property, criteria)) {
                matches.add(property);
            }
        }
        return matches;
    }

    private static int count(List<Property> properties, String category) {
        int count = 0;
        for (Property property : properties) {
            if (category.equals(property.getCategory())) {
                count++;
            }
        }
        return count;
    }
}
