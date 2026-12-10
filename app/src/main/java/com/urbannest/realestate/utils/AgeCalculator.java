package com.urbannest.realestate.utils;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

/** Age is always derived. It is never written to the database. */
public final class AgeCalculator {

    private AgeCalculator() {
    }

    public static int ageYears(LocalDate dateOfBirth, LocalDate today) {
        if (dateOfBirth == null || today == null) {
            throw new IllegalArgumentException("Date of birth and today are required");
        }
        if (dateOfBirth.isAfter(today)) {
            throw new IllegalArgumentException("Date of birth cannot be in the future");
        }
        return Period.between(dateOfBirth, today).getYears();
    }

    public static int ageYears(String isoDate, LocalDate today) {
        return ageYears(LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE), today);
    }
}
