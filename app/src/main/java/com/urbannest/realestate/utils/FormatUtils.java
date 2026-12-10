package com.urbannest.realestate.utils;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtils {

    private static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("en-AU"));

    private FormatUtils() {
    }

    public static String money(int amount) {
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-AU"));
        currency.setMaximumFractionDigits(0);
        return currency.format(amount);
    }

    public static String price(String category, int amount) {
        String formatted = money(amount);
        if (Categories.weeklyPricing(category)) {
            return formatted + " pw";
        }
        return formatted;
    }

    public static String displayDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) {
            return "";
        }
        return LocalDate.parse(isoDate).format(DISPLAY_DATE);
    }

    public static String displayDate(LocalDate date) {
        return date == null ? "" : date.format(DISPLAY_DATE);
    }
}
