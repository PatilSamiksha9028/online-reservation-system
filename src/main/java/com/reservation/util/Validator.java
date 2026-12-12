package com.reservation.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Input validation helpers for the forms. */
public final class Validator {

    public static final String DATE_PATTERN = "dd-MM-yyyy";
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validator() {}

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** True if the string is a positive whole number (digits only, max 6 digits). */
    public static boolean isNumeric(String s) {
        return s != null && s.trim().matches("\\d{1,6}");
    }

    /** Parses dd-MM-yyyy strictly; returns null if invalid (e.g. 31-02-2026). */
    public static LocalDate parseDate(String s) {
        if (isBlank(s)) return null;
        try {
            return LocalDate.parse(s.trim(), DATE_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String formatDate(LocalDate d) {
        return d.format(DATE_FMT);
    }

    /** Names: letters, spaces, dots, hyphens and apostrophes only. */
    public static boolean isValidName(String s) {
        return s != null && s.trim().matches("[\\p{L} .'-]{2,60}");
    }

    /** PNR is a 10-digit number. */
    public static boolean isValidPnr(String s) {
        return s != null && s.trim().matches("\\d{10}");
    }
}
