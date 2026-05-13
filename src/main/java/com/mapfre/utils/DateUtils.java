package com.mapfre.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;

public class DateUtils {
    // Formateador para solo FECHA (ej: "20/01/2026")
    private static final DateTimeFormatter UI_DATE_FORMATTER = DateTimeFormatter.ofPattern("d/MM/yyyy");
    // Formateador para FECHA Y HORA (ej: "20/01/2026 10:21:04")
    private static final DateTimeFormatter UI_DATETIME_FORMATTER = DateTimeFormatter.ofPattern("d/MM/yyyy HH:mm:ss");

    private static final DateTimeFormatter FLEXIBLE_FORMATTER =
            new DateTimeFormatterBuilder()
                    .appendPattern("d/MM/yyyy")
                    .optionalStart()
                    .appendPattern(" HH:mm:ss")
                    .optionalEnd()
                    .toFormatter();


    public static LocalDate parseDate(String dateString) throws DateTimeParseException {
        return LocalDate.parse(dateString, UI_DATE_FORMATTER);
    }

    public static LocalDateTime parseDateTime(String dateTimeString) throws DateTimeParseException {
        return LocalDateTime.parse(dateTimeString, UI_DATETIME_FORMATTER);
    }


    public static LocalDateTime parseToLocalDateTime(String text) {
        try {
            TemporalAccessor parsed = FLEXIBLE_FORMATTER.parse(text);

            LocalTime localTime = parsed.isSupported(ChronoField.HOUR_OF_DAY)
                    ? LocalTime.from(parsed)
                    : LocalTime.MIDNIGHT;

            return LocalDate.from(parsed).atTime(localTime);

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Unsupported date format from UI: " + text, e
            );
        }
    }


}
