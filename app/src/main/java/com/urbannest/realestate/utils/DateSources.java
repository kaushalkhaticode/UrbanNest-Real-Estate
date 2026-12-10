package com.urbannest.realestate.utils;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/** System dates used for registration and consent. Tests may replace the provider. */
public final class DateSources {

    private static DateProvider provider = new SystemDateProvider();

    private DateSources() {
    }

    public static LocalDate today() {
        return provider.today();
    }

    public static String todayIso() {
        return provider.today().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public static String nowTimestamp() {
        return OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    public static void useProvider(DateProvider replacement) {
        provider = replacement == null ? new SystemDateProvider() : replacement;
    }
}
