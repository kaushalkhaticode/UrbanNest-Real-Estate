package com.urbannest.realestate.database;

import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.utils.Categories;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Fictional Australian catalogue used to demonstrate filtering. */
public final class PropertySeeder {

    private static final String[] PLACES = {
            "Sydney", "Parramatta", "Bondi", "Blacktown", "Liverpool",
            "Melbourne", "Geelong", "Dandenong", "Richmond",
            "Brisbane", "Gold Coast", "Sunshine Coast",
            "Perth", "Fremantle", "Adelaide", "Hobart", "Canberra", "Darwin"
    };

    private static final int[] BUY_HOUSE_PRICE = {
            2150000, 1180000, 2680000, 845000, 790000,
            1620000, 735000, 640000, 1740000,
            1050000, 1280000, 960000,
            875000, 990000, 810000, 695000, 980000, 615000
    };
    private static final int[] BUY_HOUSE_BEDS = {
            4, 3, 4, 3, 4,
            3, 3, 4, 2,
            4, 3, 4,
            3, 3, 3, 2, 4, 3
    };
    private static final int[] BUY_HOUSE_YEAR = {
            1926, 1998, 1938, 2016, 2008,
            1912, 1986, 2004, 1898,
            1955, 2011, 2001,
            1978, 1932, 1920, 1905, 2018, 2014
    };
    private static final int[] BUY_HOUSE_AREA = {
            286, 310, 210, 360, 340,
            220, 280, 300, 175,
            320, 290, 270,
            330, 250, 300, 210, 260, 280
    };

    private static final int[] BUY_UNIT_PRICE = {
            890000, 620000, 1120000, 485000, 455000,
            780000, 420000, 395000, 860000,
            560000, 690000, 540000,
            470000, 610000, 450000, 410000, 590000, 365000
    };
    private static final int[] BUY_UNIT_BEDS = {
            2, 1, 2, 3, 2,
            1, 2, 2, 1,
            2, 3, 2,
            1, 2, 2, 1, 2, 2
    };
    private static final int[] BUY_UNIT_YEAR = {
            2016, 2014, 2019, 2012, 2009,
            2018, 2003, 2010, 2008,
            2017, 2021, 2015,
            2007, 2013, 2011, 1996, 2020, 2017
    };
    private static final int[] BUY_UNIT_AREA = {
            78, 54, 86, 96, 72,
            70, 88, 60, 52,
            74, 92, 68,
            64, 80, 71, 58, 84, 66
    };

    private static final int[] BUY_LAND_PRICE = {
            1450000, 720000, 1850000, 480000, 430000,
            980000, 390000, 340000, 1100000,
            620000, 810000, 550000,
            410000, 530000, 380000, 320000, 560000, 280000
    };
    private static final int[] BUY_LAND_AREA = {
            520, 640, 410, 780, 860,
            460, 920, 700, 380,
            540, 680, 1250,
            740, 560, 600, 880, 490, 1020
    };

    private static final int[] SELL_HOUSE_PRICE = {
            1980000, 1090000, 2420000, 805000, 760000,
            1490000, 705000, 615000, 1610000,
            990000, 1210000, 910000,
            840000, 955000, 775000, 670000, 940000, 590000
    };
    private static final int[] SELL_HOUSE_BEDS = {
            3, 4, 3, 3, 4,
            2, 3, 4, 3,
            3, 4, 3,
            4, 2, 3, 3, 3, 4
    };
    private static final int[] SELL_HOUSE_YEAR = {
            1910, 2002, 1928, 2014, 1994,
            1904, 1982, 2006, 1895,
            1968, 2010, 2000,
            1988, 1940, 1922, 1918, 2016, 2012
    };
    private static final int[] SELL_HOUSE_AREA = {
            240, 300, 188, 350, 330,
            200, 270, 290, 168,
            310, 280, 260,
            320, 240, 290, 200, 250, 270
    };

    private static final int[] SELL_UNIT_PRICE = {
            940000, 575000, 1080000, 465000, 440000,
            730000, 405000, 375000, 690000,
            540000, 660000, 515000,
            450000, 585000, 430000, 395000, 560000, 350000
    };
    private static final int[] SELL_UNIT_BEDS = {
            1, 2, 2, 2, 1,
            2, 1, 2, 1,
            2, 2, 1,
            2, 2, 1, 2, 2, 1
    };
    private static final int[] SELL_UNIT_YEAR = {
            2008, 2015, 2018, 2011, 2006,
            2019, 2004, 2013, 2009,
            2016, 2022, 2014,
            2010, 2012, 2005, 1998, 2020, 2017
    };
    private static final int[] SELL_UNIT_AREA = {
            61, 75, 84, 90, 58,
            72, 66, 80, 49,
            70, 88, 63,
            77, 82, 55, 60, 79, 52
    };

    private static final int[] SELL_LAND_PRICE = {
            1320000, 690000, 1680000, 455000, 410000,
            920000, 370000, 325000, 990000,
            590000, 760000, 520000,
            395000, 505000, 360000, 305000, 530000, 265000
    };
    private static final int[] SELL_LAND_AREA = {
            500, 610, 400, 760, 840,
            440, 900, 680, 360,
            520, 650, 1180,
            720, 540, 580, 860, 470, 980
    };

    private static final int[] RENT_HOUSE_PRICE = {
            1450, 720, 1650, 580, 540,
            980, 520, 480, 1100,
            690, 820, 640,
            560, 670, 530, 490, 710, 450
    };
    private static final int[] RENT_HOUSE_BEDS = {
            3, 3, 2, 4, 3,
            2, 3, 3, 2,
            4, 3, 3,
            3, 4, 3, 2, 3, 3
    };
    private static final int[] RENT_HOUSE_YEAR = {
            1994, 2005, 1924, 2018, 2007,
            1915, 1988, 2003, 1930,
            1962, 2012, 1999,
            1984, 1958, 1926, 1908, 2015, 2011
    };
    private static final int[] RENT_HOUSE_AREA = {
            260, 290, 170, 340, 320,
            190, 260, 280, 160,
            300, 275, 250,
            310, 240, 280, 185, 245, 255
    };

    private static final int[] RENT_UNIT_PRICE = {
            780, 520, 760, 420, 390,
            690, 360, 340, 740,
            480, 610, 450,
            410, 490, 380, 350, 540, 320
    };
    private static final int[] RENT_UNIT_BEDS = {
            2, 1, 1, 2, 2,
            2, 1, 1, 2,
            1, 2, 2,
            1, 2, 2, 1, 2, 1
    };
    private static final int[] RENT_UNIT_YEAR = {
            2015, 2010, 2017, 2008, 2012,
            2019, 2004, 2011, 2006,
            2018, 2020, 2014,
            2009, 2013, 2007, 1999, 2021, 2016
    };
    private static final int[] RENT_UNIT_AREA = {
            72, 48, 64, 80, 70,
            68, 55, 62, 58,
            50, 84, 66,
            60, 76, 69, 46, 82, 54
    };

    private static final int[] RENT_LAND_PRICE = {
            620, 340, 700, 290, 280,
            480, 270, 260, 520,
            330, 410, 300,
            275, 310, 265, 255, 360, 250
    };
    private static final int[] RENT_LAND_AREA = {
            600, 720, 450, 800, 900,
            500, 980, 740, 420,
            560, 700, 1300,
            780, 580, 620, 910, 510, 1100
    };

    private PropertySeeder() {
    }

    public static List<Property> catalogue() {
        List<Property> list = new ArrayList<>();
        addOriginal(list);
        addRegional(list);
        Set<String> names = new HashSet<>();
        for (Property property : list) {
            if (!names.add(property.getPropertyName().toLowerCase(Locale.ROOT))) {
                throw new IllegalStateException("Duplicate listing: " + property.getPropertyName());
            }
        }
        return list;
    }

    public static boolean isSupportedImage(String imageResource) {
        return "photo_house".equals(imageResource)
                || "photo_unit".equals(imageResource)
                || "photo_land".equals(imageResource)
                || "photo_terrace".equals(imageResource)
                || "photo_cottage".equals(imageResource)
                || "photo_queenslander".equals(imageResource);
    }

    private static void addOriginal(List<Property> list) {
        add(list, "Harbour Light House", Categories.BUY, Categories.HOUSE, "Bondi", 2450000, 3, 1928, 420, "photo_house",
                "A fictional three-bedroom house a short walk from Bondi Beach, with a north-facing garden.");
        add(list, "Parramatta Family Home", Categories.BUY, Categories.HOUSE, "Parramatta", 980000, 3, 1998, 310, "photo_house",
                "A fictional family house near Parramatta station with a double garage and level backyard.");
        add(list, "Newtown Terrace", Categories.BUY, Categories.HOUSE, "Newtown", 1650000, 2, 1910, 180, "photo_terrace",
                "A fictional Victorian terrace in Newtown with original fireplaces and a rear courtyard.");
        add(list, "Manly Beach House", Categories.BUY, Categories.HOUSE, "Manly", 2950000, 3, 2005, 380, "photo_house",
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
    }

    private static void addRegional(List<Property> list) {
        requireSameLength();
        for (int i = 0; i < PLACES.length; i++) {
            String place = PLACES[i];
            addHome(list, place + " Grove Residence", Categories.BUY, Categories.HOUSE, place,
                    BUY_HOUSE_PRICE[i], BUY_HOUSE_BEDS[i], BUY_HOUSE_YEAR[i], BUY_HOUSE_AREA[i], i);
            addHome(list, place + " Quay Apartment", Categories.BUY, Categories.UNIT, place,
                    BUY_UNIT_PRICE[i], BUY_UNIT_BEDS[i], BUY_UNIT_YEAR[i], BUY_UNIT_AREA[i], i);
            addLot(list, place + " Hillside Lot", Categories.BUY, place, BUY_LAND_PRICE[i], BUY_LAND_AREA[i], i);

            addHome(list, place + " Sale House", Categories.SELL, Categories.HOUSE, place,
                    SELL_HOUSE_PRICE[i], SELL_HOUSE_BEDS[i], SELL_HOUSE_YEAR[i], SELL_HOUSE_AREA[i], i);
            addHome(list, place + " Sale Apartment", Categories.SELL, Categories.UNIT, place,
                    SELL_UNIT_PRICE[i], SELL_UNIT_BEDS[i], SELL_UNIT_YEAR[i], SELL_UNIT_AREA[i], i);
            addLot(list, place + " Sale Block", Categories.SELL, place, SELL_LAND_PRICE[i], SELL_LAND_AREA[i], i);

            addHome(list, place + " Rental House", Categories.RENT, Categories.HOUSE, place,
                    RENT_HOUSE_PRICE[i], RENT_HOUSE_BEDS[i], RENT_HOUSE_YEAR[i], RENT_HOUSE_AREA[i], i);
            addHome(list, place + " Rental Apartment", Categories.RENT, Categories.UNIT, place,
                    RENT_UNIT_PRICE[i], RENT_UNIT_BEDS[i], RENT_UNIT_YEAR[i], RENT_UNIT_AREA[i], i);
            addLot(list, place + " Rental Lot", Categories.RENT, place, RENT_LAND_PRICE[i], RENT_LAND_AREA[i], i);
        }
    }

    private static void addHome(List<Property> list, String name, String category, String type, String place,
                                int price, int bedrooms, int year, int area, int variant) {
        add(list, name, category, type, place, price, bedrooms, year, area, imageFor(type, place),
                describeHome(name, category, type, place, price, bedrooms, year, area, variant));
    }

    private static void addLot(List<Property> list, String name, String category, String place,
                               int price, int area, int variant) {
        add(list, name, category, Categories.LAND, place, price, 0, 0, area, "photo_land",
                describeLot(name, category, place, price, area, variant));
    }

    private static String describeHome(String name, String category, String type, String place,
                                       int price, int bedrooms, int year, int area, int variant) {
        return name + " is a fictional " + bedrooms + "-bedroom " + type.toLowerCase(Locale.ROOT)
                + " in " + place + ", " + region(place) + ". Built in " + year + ", it covers "
                + area + " square metres. " + offer(category, price) + " " + homeFeature(variant)
                + " " + placeNote(place);
    }

    private static String describeLot(String name, String category, String place, int price, int area, int variant) {
        return name + " is a fictional vacant residential lot of " + area
                + " square metres in " + place + ", " + region(place)
                + ". No dwelling is included, so bedrooms and year built do not apply. "
                + offer(category, price) + " " + landFeature(variant) + " " + placeNote(place);
    }

    private static String offer(String category, int price) {
        if (Categories.RENT.equals(category)) {
            return "The fictional weekly rent is $" + price + ".";
        }
        if (Categories.SELL.equals(category)) {
            return "It is recorded as a fictional comparable sale at $" + price + ".";
        }
        return "The fictional asking price is $" + price + ".";
    }

    private static String homeFeature(int variant) {
        String[] features = {
                "The living room faces the garden and there is space for one car.",
                "A covered deck opens off the meals area.",
                "Storage is built in along the hallway.",
                "The main bedroom has a private outlook."
        };
        return features[Math.floorMod(variant, features.length)];
    }

    private static String landFeature(int variant) {
        String[] features = {
                "The lot is level, with street access along one boundary.",
                "Services are described as available at the street, subject to local approval.",
                "The frontage is wide enough for a single dwelling setback.",
                "A corner position gives the lot two street frontages in this fictional brief."
        };
        return features[Math.floorMod(variant, features.length)];
    }

    private static String region(String place) {
        switch (place) {
            case "Sydney":
            case "Parramatta":
            case "Bondi":
            case "Blacktown":
            case "Liverpool":
                return "NSW";
            case "Melbourne":
            case "Geelong":
            case "Dandenong":
            case "Richmond":
                return "VIC";
            case "Brisbane":
            case "Gold Coast":
            case "Sunshine Coast":
                return "QLD";
            case "Perth":
            case "Fremantle":
                return "WA";
            case "Adelaide":
                return "SA";
            case "Hobart":
                return "TAS";
            case "Canberra":
                return "ACT";
            case "Darwin":
                return "NT";
            default:
                return "Australia";
        }
    }

    private static String placeNote(String place) {
        switch (place) {
            case "Sydney":
                return "Trains and harbour ferries are part of the surrounding fictional neighbourhood.";
            case "Parramatta":
                return "The river walks and Parramatta station are a short trip away in this brief.";
            case "Bondi":
                return "The coastal walk and beach sit nearby in this fictional address.";
            case "Blacktown":
                return "Local shops and the rail line are within an easy drive in this brief.";
            case "Liverpool":
                return "The Georges River parklands are the nearby outdoor reference for this listing.";
            case "Melbourne":
                return "Tram routes and inner-city parks are the transport context for this brief.";
            case "Geelong":
                return "The waterfront and central Geelong are the local reference points.";
            case "Dandenong":
                return "Dandenong market and the rail corridor are nearby in this fictional brief.";
            case "Richmond":
                return "Cafe streets and sporting grounds are part of this Richmond brief.";
            case "Brisbane":
                return "River CityCat stops and inner-city paths are the local context.";
            case "Gold Coast":
                return "The light rail and beach suburbs frame this Gold Coast brief.";
            case "Sunshine Coast":
                return "The listing uses the Sunshine Coast hinterland and beach corridor as its setting.";
            case "Perth":
                return "The Swan River and suburban rail are the local reference points.";
            case "Fremantle":
                return "The port, markets and limestone streets are the setting for this brief.";
            case "Adelaide":
                return "Park lands and the city tram are the neighbourhood context.";
            case "Hobart":
                return "The Derwent and the mountain backdrop are the setting for this brief.";
            case "Canberra":
                return "Cycle paths and a town-centre bus route are the local context.";
            case "Darwin":
                return "A shaded yard matters in this fictional Darwin dry-season brief.";
            default:
                return "The address is in an established Australian neighbourhood.";
        }
    }

    private static String imageFor(String type, String place) {
        if (Categories.UNIT.equals(type)) {
            return "photo_unit";
        }
        if ("Brisbane".equals(place) || "Gold Coast".equals(place) || "Sunshine Coast".equals(place)) {
            return "photo_queenslander";
        }
        if ("Fremantle".equals(place) || "Adelaide".equals(place) || "Hobart".equals(place)) {
            return "photo_cottage";
        }
        if ("Sydney".equals(place) || "Bondi".equals(place) || "Richmond".equals(place) || "Melbourne".equals(place)) {
            return "photo_terrace";
        }
        return "photo_house";
    }

    private static void requireSameLength() {
        int expected = PLACES.length;
        int[][] arrays = {
                BUY_HOUSE_PRICE, BUY_HOUSE_BEDS, BUY_HOUSE_YEAR, BUY_HOUSE_AREA,
                BUY_UNIT_PRICE, BUY_UNIT_BEDS, BUY_UNIT_YEAR, BUY_UNIT_AREA,
                BUY_LAND_PRICE, BUY_LAND_AREA,
                SELL_HOUSE_PRICE, SELL_HOUSE_BEDS, SELL_HOUSE_YEAR, SELL_HOUSE_AREA,
                SELL_UNIT_PRICE, SELL_UNIT_BEDS, SELL_UNIT_YEAR, SELL_UNIT_AREA,
                SELL_LAND_PRICE, SELL_LAND_AREA,
                RENT_HOUSE_PRICE, RENT_HOUSE_BEDS, RENT_HOUSE_YEAR, RENT_HOUSE_AREA,
                RENT_UNIT_PRICE, RENT_UNIT_BEDS, RENT_UNIT_YEAR, RENT_UNIT_AREA,
                RENT_LAND_PRICE, RENT_LAND_AREA
        };
        for (int[] values : arrays) {
            if (values.length != expected) {
                throw new IllegalStateException("Catalogue array length " + values.length + " != " + expected);
            }
        }
    }

    private static void add(List<Property> list, String name, String category, String type, String suburb,
                            int price, int bedrooms, int year, int area, String image, String description) {
        if (!Categories.isCategory(category) || !Categories.isPropertyType(type)) {
            throw new IllegalStateException("Invalid classification for " + name);
        }
        if (name == null || name.trim().isEmpty() || suburb == null || suburb.trim().isEmpty()) {
            throw new IllegalStateException("Missing name or suburb");
        }
        if (description == null || description.length() < 40) {
            throw new IllegalStateException("Description too short for " + name);
        }
        if (!isSupportedImage(image) || area <= 0) {
            throw new IllegalStateException("Invalid image or area for " + name);
        }
        boolean rent = Categories.RENT.equals(category);
        int minPrice = rent ? 250 : 150_000;
        int maxPrice = rent ? 2_000 : 3_000_000;
        if (price < minPrice || price > maxPrice) {
            throw new IllegalStateException("Price out of range for " + name + ": " + price);
        }
        if (Categories.isLand(type)) {
            if (bedrooms != 0 || year != 0) {
                throw new IllegalStateException("Land must not invent bedrooms or a build year: " + name);
            }
        } else if (bedrooms < 1 || year < 1800 || year > 2026) {
            throw new IllegalStateException("Unrealistic dwelling details for " + name);
        }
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
