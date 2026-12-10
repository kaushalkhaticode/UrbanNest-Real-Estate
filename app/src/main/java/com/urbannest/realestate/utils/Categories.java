package com.urbannest.realestate.utils;

public final class Categories {

    public static final String BUY = "Buy";
    public static final String SELL = "Sell";
    public static final String RENT = "Rent";
    public static final String HOUSE = "House";
    public static final String UNIT = "Unit/Apartment";
    public static final String LAND = "Land";

    public static final String[] STATES = {"NSW", "VIC", "QLD", "WA", "SA", "TAS", "ACT", "NT"};

    private Categories() {
    }

    public static boolean isCategory(String value) {
        return BUY.equals(value) || SELL.equals(value) || RENT.equals(value);
    }

    public static boolean isPropertyType(String value) {
        return HOUSE.equals(value) || UNIT.equals(value) || LAND.equals(value);
    }

    public static boolean isLand(String propertyType) {
        return LAND.equals(propertyType);
    }

    public static boolean weeklyPricing(String category) {
        return RENT.equals(category);
    }
}
