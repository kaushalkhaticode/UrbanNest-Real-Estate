package com.urbannest.realestate.utils;

import org.junit.After;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class AgeAndDateTest {

    @After
    public void resetClock() {
        DateSources.useProvider(new SystemDateProvider());
    }

    @Test
    public void ageIsCalculatedFromTheDateOfBirth() {
        LocalDate today = LocalDate.of(2026, 12, 10);
        assertEquals(36, AgeCalculator.ageYears(LocalDate.of(1990, 5, 15), today));
        assertEquals(35, AgeCalculator.ageYears(LocalDate.of(1990, 12, 11), today));
        assertEquals(0, AgeCalculator.ageYears(today, today));
    }

    @Test
    public void registrationDateUsesTheInjectedSystemDate() {
        DateSources.useProvider(() -> LocalDate.of(2026, 12, 10));
        assertEquals("2026-12-10", DateSources.todayIso());
    }

    @Test
    public void customerSchemaDoesNotStoreAge() {
        assertFalse(DatabaseTables.customers().toLowerCase().contains("age"));
    }

    /** Keeps the schema assertion in the utils test package without a database. */
    private static final class DatabaseTables {
        static String customers() {
            return com.urbannest.realestate.database.DatabaseContract.CREATE_CUSTOMERS;
        }
    }
}
