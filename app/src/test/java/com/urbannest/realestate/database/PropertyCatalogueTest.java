package com.urbannest.realestate.database;

import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.models.SearchCriteria;
import com.urbannest.realestate.utils.Categories;
import com.urbannest.realestate.utils.PropertyMatcher;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PropertyCatalogueTest {

    private static final String[] PLACES = {
            "Sydney", "Parramatta", "Bondi", "Blacktown", "Liverpool",
            "Melbourne", "Geelong", "Dandenong", "Richmond",
            "Brisbane", "Gold Coast", "Sunshine Coast",
            "Perth", "Fremantle", "Adelaide", "Hobart", "Canberra", "Darwin"
    };

    @Test
    public void catalogueHasAtLeastFiftyOfEachCategoryAndEveryPropertyType() {
        List<Property> catalogue = PropertySeeder.catalogue();
        assertEquals(196, catalogue.size());
        assertEquals(66, count(catalogue, Categories.BUY, null));
        assertEquals(64, count(catalogue, Categories.SELL, null));
        assertEquals(66, count(catalogue, Categories.RENT, null));
        for (String category : new String[]{Categories.BUY, Categories.SELL, Categories.RENT}) {
            assertTrue(count(catalogue, category, Categories.HOUSE) >= 12);
            assertTrue(count(catalogue, category, Categories.UNIT) >= 12);
            assertTrue(count(catalogue, category, Categories.LAND) >= 12);
        }
    }

    @Test
    public void listingsAreUniqueRealisticAndUseLocalImages() {
        Set<String> names = new HashSet<>();
        for (Property property : PropertySeeder.catalogue()) {
            assertTrue(names.add(property.getPropertyName().toLowerCase(Locale.ROOT)));
            assertTrue(property.getDescription().length() >= 40);
            assertTrue(PropertySeeder.isSupportedImage(property.getImageResource()));
            assertTrue(property.getArea() > 0);
            boolean rent = Categories.RENT.equals(property.getCategory());
            if (rent) {
                assertTrue(property.getPrice() >= 250 && property.getPrice() <= 2000);
            } else {
                assertTrue(property.getPrice() >= 150_000 && property.getPrice() <= 3_000_000);
            }
            if (Categories.isLand(property.getPropertyType())) {
                assertEquals(0, property.getBedrooms());
                assertEquals(0, property.getYearBuilt());
                assertEquals("photo_land", property.getImageResource());
            } else {
                assertTrue(property.getBedrooms() >= 1);
                assertTrue(property.getYearBuilt() >= 1800 && property.getYearBuilt() <= 2026);
            }
        }
    }

    @Test
    public void everyRequestedPlaceAppearsInBuySellAndRent() {
        List<Property> catalogue = PropertySeeder.catalogue();
        for (String place : PLACES) {
            for (String category : new String[]{Categories.BUY, Categories.SELL, Categories.RENT}) {
                boolean found = false;
                for (Property property : catalogue) {
                    if (category.equals(property.getCategory()) && place.equalsIgnoreCase(property.getSuburb())) {
                        found = true;
                        break;
                    }
                }
                assertTrue(category + " " + place, found);
            }
        }
    }

    @Test
    public void sampleSearchesMatchOnlyTheExpectedListings() {
        assertOnly("Sydney Grove Residence", buyHouse("Sydney", 2_000_000, 2_300_000, null, null, null));
        assertOnly("Harbour Light House", buyHouse("bondi", 2_000_000, 3_000_000, 3, null, null));
        assertOnly("Blacktown Grove Residence", buyHouse("BLACKTOWN", 150_000, 3_000_000, null, 2015, null));
        assertOnly("Sunshine Coast Hillside Lot", buyLand(1_100));
        assertOnly("Darwin Sale Block", criteria(Categories.SELL, Categories.LAND, "darwin", 200_000, 300_000, null, null, null));
        assertOnly("Melbourne Rental Apartment", criteria(Categories.RENT, Categories.UNIT, "melbourne", 650, 750, null, null, null));
        assertOnly("Darwin Rental Lot", criteria(Categories.RENT, Categories.LAND, "Darwin", 250, 250, 4, 1990, null));
        assertOnly("Sydney Rental House", criteria(Categories.RENT, Categories.HOUSE, "SYDNEY", 1400, 1500, 3, null, null));
        assertOnly("Glenelg Coastal Block", criteria(Categories.BUY, Categories.LAND, "Glenelg", 1, 1_000_000, 3, 2000, null));
        assertOnly("Bondi Beach Apartment", criteria(Categories.RENT, Categories.UNIT, "Bondi", 900, 1000, 2, null, null));
        assertOnly("Manly House", criteria(Categories.RENT, Categories.HOUSE, "Manly", 1000, 1500, 3, null, null));
    }

    @Test
    public void emptyAndCrossPriceSearchesReturnNothing() {
        assertTrue(filter(buyHouse("Sydney", 100, 200, null, null, null)).isEmpty());
        assertTrue(filter(buyHouse("Zzyzx", 150_000, 3_000_000, null, null, null)).isEmpty());
        assertTrue(filter(criteria(Categories.RENT, Categories.HOUSE, "Sydney", 500_000, 3_000_000, null, null, null)).isEmpty());
        assertTrue(filter(criteria(Categories.BUY, Categories.HOUSE, "Sydney", 250, 2_000, null, null, null)).isEmpty());
        assertTrue(filter(criteria(Categories.SELL, Categories.UNIT, "No Such Suburb", 150_000, 3_000_000, null, null, null)).isEmpty());
    }

    @Test
    public void optionalBedroomYearAndAreaFiltersNarrowTheSameSuburb() {
        List<Property> anyBedroom = filter(buyHouse("Bondi", 2_000_000, 3_000_000, null, null, null));
        List<Property> threeBedroom = filter(buyHouse("Bondi", 2_000_000, 3_000_000, 3, null, null));
        assertTrue(anyBedroom.size() > threeBedroom.size());
        assertEquals(1, threeBedroom.size());

        List<Property> bondi = filter(buyHouse("Bondi", 150_000, 3_000_000, null, null, null));
        List<Property> from1930 = filter(buyHouse("Bondi", 150_000, 3_000_000, null, 1930, null));
        assertTrue(bondi.size() > from1930.size());
        assertEquals(1, from1930.size());
        assertEquals("Bondi Grove Residence", from1930.get(0).getPropertyName());
    }

    private static SearchCriteria buyHouse(String suburb, int min, int max, Integer bedrooms, Integer year, Integer area) {
        return criteria(Categories.BUY, Categories.HOUSE, suburb, min, max, bedrooms, year, area);
    }

    private static SearchCriteria buyLand(int minArea) {
        return criteria(Categories.BUY, Categories.LAND, "", 150_000, 3_000_000, 5, 2020, minArea);
    }

    private static SearchCriteria criteria(String category, String type, String suburb, int min, int max,
                                           Integer bedrooms, Integer year, Integer area) {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setCategory(category);
        criteria.setPropertyType(type);
        criteria.setSuburb(suburb);
        criteria.setMinPrice(min);
        criteria.setMaxPrice(max);
        criteria.setBedrooms(bedrooms);
        criteria.setMinYear(year);
        criteria.setMinArea(area);
        return criteria;
    }

    private static void assertOnly(String name, SearchCriteria criteria) {
        List<Property> matches = filter(criteria);
        assertEquals(name, 1, matches.size());
        assertEquals(name, matches.get(0).getPropertyName());
    }

    private static List<Property> filter(SearchCriteria criteria) {
        java.util.ArrayList<Property> matches = new java.util.ArrayList<>();
        for (Property property : PropertySeeder.catalogue()) {
            if (PropertyMatcher.matches(property, criteria)) {
                matches.add(property);
            }
        }
        return matches;
    }

    private static int count(List<Property> properties, String category, String type) {
        int count = 0;
        for (Property property : properties) {
            if (category.equals(property.getCategory()) && (type == null || type.equals(property.getPropertyType()))) {
                count++;
            }
        }
        return count;
    }
}
