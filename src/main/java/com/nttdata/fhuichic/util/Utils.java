package com.nttdata.fhuichic.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class Utils {

    public static Optional<LocalDate> parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return Optional.empty();
        try {
            return Optional.of(LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Expected: dd-MM-yyyy");
        }
    }

    public static boolean isValidDate(String date) {
        if (date == null || date.isEmpty()) return false;
        try {
            LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        } catch (DateTimeParseException ex) {
            return false;
        }
        return true;
    }

    public static boolean isEqualsDate(String date1, String date2) {
        if (date1 == null || date2 == null) return false;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

            LocalDate parsedDate = LocalDate.parse(date1, formatter);
            if (!date2.contains("T")) return false;
            LocalDate parsedDate2 = LocalDate.parse(date2.split("T")[0], formatter);
            return parsedDate.isEqual(parsedDate2);
        } catch (DateTimeParseException ex) {
            return false;
        }
    }
}
