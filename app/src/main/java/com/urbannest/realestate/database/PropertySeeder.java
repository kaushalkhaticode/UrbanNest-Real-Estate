package com.urbannest.realestate.database;

import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.utils.Categories;

import java.util.ArrayList;
import java.util.List;

/** Fictional Australian catalogue used to demonstrate filtering. */
public final class PropertySeeder {

    private PropertySeeder() {
    }

    public static List<Property> catalogue() {
        List<Property> list = new ArrayList<>();
        add(list, "Harbour Light House", Categories.BUY, Categories.HOUSE, "Bondi", 2450000, 3, 1928, 420, "photo_house",
                "A fictional three-bedroom house a short walk from Bondi Beach, with a north-facing garden.");
        add(list, "Parramatta Family Home", Categories.BUY, Categories.HOUSE, "Parramatta", 980000, 3, 1998, 310, "photo_house",
                "A fictional family house near Parramatta station with a double garage and level backyard.");
        add(list, "Newtown Terrace", Categories.BUY, Categories.HOUSE, "Newtown", 1650000, 2, 1910, 180, "photo_terrace",
                "A fictional Victorian terrace in Newtown with original fireplaces and a rear courtyard.");
        add(list, "Manly Beach House", Categories.BUY, Categories.HOUSE, "Manly", 3200000, 3, 2005, 380, "photo_house",
                "A fictional contemporary house above the Manly beachfront with ocean glimpses.");
        add(list, "Richmond Edwardian", Categories.BUY, Categories.HOUSE, "Richmond", 1450000, 2, 1920, 220, "photo_terrace",
                "A fictional Edwardian house in Richmond with high ceilings and a rear studio.");
        add(list, "St Kilda Apartment", Categories.BUY, Categories.UNIT, "St Kilda", 620000, 1, 2016, 58, "photo_unit",
                "A fictional one-bedroom apartment near Acland Street with a balcony and secure parking.");
        add(list, "South Yarra Apartment", Categories.BUY, Categories.UNIT, "South Yarra", 890000, 2, 2019, 75, "photo_unit",
                "A fictional two-bedroom apartment in South Yarra with a communal roof terrace.");
        add(list, "Fortitude Valley Unit", Categories.BUY, Categories.UNIT, "Fortitude Valley", 540000, 1, 2014, 52, "photo_unit",
                "A fictional apartment in Fortitude Valley, close to cafes and the valley station.");
        add(list, "Fremantle Cottage", Categories.BUY, Categories.HOUSE, "Fremantle", 875000, 2, 1935, 260, "photo_cottage",
                "A fictional limestone cottage in Fremantle with a productive garden.");
        add(list, "Kingston Townhouse", Categories.BUY, Categories.UNIT, "Kingston", 780000, 2, 2012, 110, "photo_unit",
                "A fictional townhouse in Kingston with a courtyard and a lock-up garage.");
        add(list, "Glenelg Coastal Block", Categories.BUY, Categories.LAND, "Glenelg", 690000, 0, 0, 450, "photo_land",
                "A fictional residential block near Glenelg, suitable for a new home subject to council rules.");
        add(list, "Cullen Bay Land", Categories.BUY, Categories.LAND, "Cullen Bay", 420000, 0, 0, 600, "photo_land",
                "A fictional vacant lot in Cullen Bay with a wide frontage.");
        add(list, "Surry Hills Terrace", Categories.SELL, Categories.HOUSE, "Surry Hills", 2100000, 3, 1895, 160, "photo_terrace",
                "Comparable sale: a fictional terrace in Surry Hills used to gauge an inner-city asking range.");
        add(list, "Carlton Victorian", Categories.SELL, Categories.HOUSE, "Carlton", 1320000, 2, 1905, 190, "photo_terrace",
                "Comparable sale: a fictional Carlton house with period detailing and a laneway garage.");
        add(list, "Paddington Queenslander", Categories.SELL, Categories.HOUSE, "Paddington", 1550000, 3, 1925, 340, "photo_queenslander",
                "Comparable sale: a fictional Queenslander in Paddington set on a leafy block.");
        add(list, "Subiaco Family Home", Categories.SELL, Categories.HOUSE, "Subiaco", 1180000, 3, 2001, 360, "photo_house",
                "Comparable sale: a fictional family home in Subiaco close to parks and the high street.");
        add(list, "North Adelaide Villa", Categories.SELL, Categories.HOUSE, "North Adelaide", 1250000, 3, 1915, 400, "photo_cottage",
                "Comparable sale: a fictional villa in North Adelaide with a return veranda.");
        add(list, "Battery Point Cottage", Categories.SELL, Categories.HOUSE, "Battery Point", 980000, 2, 1880, 210, "photo_cottage",
                "Comparable sale: a fictional sandstone cottage in Battery Point with harbour glimpses.");
        add(list, "Bondi Apartment", Categories.SELL, Categories.UNIT, "Bondi", 1150000, 2, 2018, 82, "photo_unit",
                "Comparable sale: a fictional two-bedroom apartment near Bondi Beach.");
        add(list, "Richmond Apartment", Categories.SELL, Categories.UNIT, "Richmond", 710000, 1, 2008, 48, "photo_unit",
                "Comparable sale: a fictional one-bedroom apartment in Richmond.");
        add(list, "New Farm Land", Categories.SELL, Categories.LAND, "New Farm", 890000, 0, 0, 320, "photo_land",
                "Comparable sale: a fictional development site in New Farm.");
        add(list, "Parramatta Development Site", Categories.SELL, Categories.LAND, "Parramatta", 760000, 0, 0, 510, "photo_land",
                "Comparable sale: a fictional corner block in Parramatta.");
        add(list, "Bondi Beach Apartment", Categories.RENT, Categories.UNIT, "Bondi", 950, 2, 2015, 70, "photo_unit",
                "A fictional furnished apartment for rent, two streets back from Bondi Beach.");
        add(list, "Newtown Studio", Categories.RENT, Categories.UNIT, "Newtown", 520, 1, 1975, 35, "photo_unit",
                "A fictional compact studio for rent above a quiet Newtown side street.");
        add(list, "Manly House", Categories.RENT, Categories.HOUSE, "Manly", 1400, 3, 1995, 280, "photo_house",
                "A fictional three-bedroom house for rent with a yard and a car space.");
        add(list, "Parramatta Unit", Categories.RENT, Categories.UNIT, "Parramatta", 480, 1, 2010, 55, "photo_unit",
                "A fictional one-bedroom unit for rent near the Parramatta River.");
        add(list, "Richmond House", Categories.RENT, Categories.HOUSE, "Richmond", 780, 2, 1930, 150, "photo_terrace",
                "A fictional two-bedroom house for rent with a small courtyard.");
        add(list, "St Kilda Apartment Lease", Categories.RENT, Categories.UNIT, "St Kilda", 610, 2, 2004, 64, "photo_unit",
                "A fictional two-bedroom apartment for rent near the St Kilda foreshore.");
        add(list, "Fortitude Valley Apartment", Categories.RENT, Categories.UNIT, "Fortitude Valley", 560, 1, 2018, 50, "photo_unit",
                "A fictional apartment for rent with building security and a pool.");
        add(list, "Fremantle House", Categories.RENT, Categories.HOUSE, "Fremantle", 690, 3, 1960, 300, "photo_cottage",
                "A fictional three-bedroom house for rent a short cycle from Fremantle markets.");
        add(list, "Kingston Apartment", Categories.RENT, Categories.UNIT, "Kingston", 580, 2, 2011, 78, "photo_unit",
                "A fictional apartment for rent near the Kingston foreshore.");
        add(list, "Battery Point House", Categories.RENT, Categories.HOUSE, "Battery Point", 720, 2, 1920, 180, "photo_cottage",
                "A fictional cottage for rent on a quiet Battery Point lane.");
        add(list, "South Yarra Apartment Lease", Categories.RENT, Categories.UNIT, "South Yarra", 850, 2, 2020, 68, "photo_unit",
                "A fictional apartment for rent with a study nook and building gym.");
        add(list, "Subiaco House", Categories.RENT, Categories.HOUSE, "Subiaco", 750, 3, 1988, 260, "photo_house",
                "A fictional house for rent with three bedrooms and a lock-up garage.");
        return list;
    }

    private static void add(List<Property> list, String name, String category, String type, String suburb,
                            int price, int bedrooms, int year, int area, String image, String description) {
        Property property = new Property();
        property.setPropertyName(name);
        property.setCategory(category);
        property.setPropertyType(type);
        property.setSuburb(suburb);
        property.setPrice(price);
        property.setBedrooms(bedrooms);
        property.setYearBuilt(year);
        property.setArea(area);
        property.setImageResource(image);
        property.setDescription(description);
        list.add(property);
    }
}
