package com.urbannest.realestate.models;

import java.util.Objects;

/** Filters used to match catalogue properties. Notes are kept with the request but do not filter listings. */
public class SearchCriteria {

    private String category = "";
    private String propertyType = "";
    private String suburb = "";
    private int minPrice;
    private int maxPrice;
    private Integer bedrooms;
    private Integer minYear;
    private Integer minArea;
    private String notes = "";

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category == null ? "" : category;
    }

    public String getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(String propertyType) {
        this.propertyType = propertyType == null ? "" : propertyType;
    }

    public String getSuburb() {
        return suburb;
    }

    public void setSuburb(String suburb) {
        this.suburb = suburb == null ? "" : suburb;
    }

    public int getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(int minPrice) {
        this.minPrice = minPrice;
    }

    public int getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(int maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Integer getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(Integer bedrooms) {
        this.bedrooms = bedrooms;
    }

    public Integer getMinYear() {
        return minYear;
    }

    public void setMinYear(Integer minYear) {
        this.minYear = minYear;
    }

    public Integer getMinArea() {
        return minArea;
    }

    public void setMinArea(Integer minArea) {
        this.minArea = minArea;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }

    public boolean sameFilters(SearchCriteria other) {
        if (other == null) {
            return false;
        }
        return Objects.equals(norm(category), norm(other.category))
                && Objects.equals(norm(propertyType), norm(other.propertyType))
                && Objects.equals(norm(suburb), norm(other.suburb))
                && minPrice == other.minPrice
                && maxPrice == other.maxPrice
                && Objects.equals(bedrooms, other.bedrooms)
                && Objects.equals(minYear, other.minYear)
                && Objects.equals(minArea, other.minArea);
    }

    private static String norm(String value) {
        return value == null ? "" : value.trim().toLowerCase(java.util.Locale.ROOT);
    }
}
