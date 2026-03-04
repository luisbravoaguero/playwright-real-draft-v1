package com.mapfre.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateUtils {
    // Formateador para solo FECHA (ej: "20/01/2026")
    private static final DateTimeFormatter UI_DATE_FORMATTER = DateTimeFormatter.ofPattern("d/MM/yyyy");
    // Formateador para FECHA Y HORA (ej: "20/01/2026 10:21:04")
    private static final DateTimeFormatter UI_DATETIME_FORMATTER = DateTimeFormatter.ofPattern("d/MM/yyyy HH:mm:ss");

    public static LocalDate parseDate(String dateString) throws DateTimeParseException {
        return LocalDate.parse(dateString, UI_DATE_FORMATTER);
    }

    public static LocalDateTime parseDateTime(String dateTimeString) throws DateTimeParseException {
        return LocalDateTime.parse(dateTimeString, UI_DATETIME_FORMATTER);
    }
}
