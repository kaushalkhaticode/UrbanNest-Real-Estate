package com.urbannest.realestate.utils;

import java.time.LocalDate;
import java.util.regex.Pattern;

/** Input rules shared by the profile and criteria screens and by unit tests. */
public final class Validators {

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NAME = Pattern.compile("^[\\p{L}][\\p{L} .'-]{1,79}$");
    private static final Pattern LICENCE = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9 \\-]{3,19}$");
    private static final Pattern SUBURB = Pattern.compile("^[\\p{L}][\\p{L} .'-]{1,59}$");

    private Validators() {
    }

    public static boolean isRequiredText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isFullName(String value) {
        return value != null && NAME.matcher(value.trim()).matches();
    }

    public static boolean isAddress(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        return trimmed.length() >= 8 && trimmed.length() <= 200;
    }

    public static boolean isEmail(String value) {
        return value != null && value.trim().length() <= 120 && EMAIL.matcher(value.trim()).matches();
    }

    public static String normalisePhone(String raw) {
        if (raw == null) {
            return "";
        }
        String compact = raw.replaceAll("[\\s\\-()]", "");
        if (compact.startsWith("+61")) {
            compact = "0" + compact.substring(3);
        } else if (compact.startsWith("61") && compact.length() == 11) {
            compact = "0" + compact.substring(2);
        }
        return compact;
    }

    /** Accepts Australian mobiles and geographic numbers, including +61. */
    public static boolean isAustralianPhone(String raw) {
        return normalisePhone(raw).matches("^0[23478]\\d{8}$");
    }

    /**
     * The licence type is not specified, so this checks only that a short reference
     * was entered. It does not invent a state-specific licence pattern.
     */
    public static boolean isLicenceNumber(String value) {
        return value != null && LICENCE.matcher(value.trim()).matches();
    }

    public static boolean isState(String value) {
        if (value == null) {
            return false;
        }
        for (String state : Categories.STATES) {
            if (state.equals(value.trim())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSuburb(String value) {
        return value != null && SUBURB.matcher(value.trim()).matches();
    }

    public static boolean isNotFuture(LocalDate date, LocalDate today) {
        return date != null && today != null && !date.isAfter(today);
    }

    public static Integer parsePrice(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            long value = Long.parseLong(raw.trim().replace(",", "").replace("$", ""));
            if (value < 0 || value > 100_000_000L) {
                return null;
            }
            return (int) value;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static boolean isPriceRangeValid(int min, int max) {
        return min >= 0 && max >= 1 && min <= max;
    }

    /** Empty is valid. A present value must fall inside the inclusive bounds. */
    public static Integer parseOptionalInt(String raw, int min, int max) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            if (value < min || value > max) {
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static boolean isOptionalIntValid(String raw, int min, int max) {
        if (raw == null || raw.trim().isEmpty()) {
            return true;
        }
        return parseOptionalInt(raw, min, max) != null;
    }

    public static boolean isNotesValid(String notes) {
        return notes == null || notes.trim().length() <= 500;
    }
}
