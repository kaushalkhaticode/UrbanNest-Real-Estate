package com.urbannest.realestate.utils;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ValidatorsTest {

    @Test
    public void requiredTextRejectsBlankValues() {
        assertFalse(Validators.isRequiredText(null));
        assertFalse(Validators.isRequiredText("   "));
        assertTrue(Validators.isRequiredText("Alex"));
    }

    @Test
    public void emailAndPhoneRules() {
        assertTrue(Validators.isEmail("alex@example.com"));
        assertFalse(Validators.isEmail("alex.example.com"));
        assertFalse(Validators.isEmail("alex@example"));
        assertTrue(Validators.isAustralianPhone("0412 345 678"));
        assertTrue(Validators.isAustralianPhone("+61 412 345 678"));
        assertTrue(Validators.isAustralianPhone("(02) 9876 5432"));
        assertFalse(Validators.isAustralianPhone("12345"));
        assertFalse(Validators.isAustralianPhone("041234567"));
    }

    @Test
    public void licenceDoesNotImposeAStateFormat() {
        assertTrue(Validators.isLicenceNumber("AB12"));
        assertTrue(Validators.isLicenceNumber("N 1234567"));
        assertFalse(Validators.isLicenceNumber("A"));
        assertFalse(Validators.isLicenceNumber(""));
        assertFalse(Validators.isLicenceNumber("bad!"));
    }

    @Test
    public void futureDateOfBirthIsRejected() {
        LocalDate today = LocalDate.of(2026, 12, 10);
        assertTrue(Validators.isNotFuture(LocalDate.of(1990, 5, 15), today));
        assertTrue(Validators.isNotFuture(today, today));
        assertFalse(Validators.isNotFuture(today.plusDays(1), today));
    }

    @Test
    public void priceRangeMustBeOrdered() {
        assertTrue(Validators.isPriceRangeValid(500000, 900000));
        assertFalse(Validators.isPriceRangeValid(900000, 500000));
        assertFalse(Validators.isPriceRangeValid(0, 0));
        assertTrue(Validators.parsePrice("1,250,000") == 1250000);
        assertTrue(Validators.parsePrice("abc") == null);
    }
}
