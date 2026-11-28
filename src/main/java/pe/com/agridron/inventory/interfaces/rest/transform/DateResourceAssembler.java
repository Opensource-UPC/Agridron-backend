package pe.com.agridron.inventory.interfaces.rest.transform;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Converts the JSON dates ({@code yyyy-MM-dd}) to {@link LocalDate} and back.
 */
public final class DateResourceAssembler {

    private DateResourceAssembler() {
    }

    /**
     * Converts a required date.
     *
     * @throws IllegalArgumentException if it is empty or has another format
     */
    public static LocalDate toRequiredDate(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("%s is required".formatted(field));
        }
        return parse(value, field);
    }

    /**
     * Converts an optional date: empty text or {@code null} -> no date.
     *
     * @throws IllegalArgumentException if it has another format
     */
    public static LocalDate toOptionalDate(String value, String field) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return parse(value, field);
    }

    /**
     * Returns the date in {@code yyyy-MM-dd} format, or {@code null} if there is no date.
     */
    public static String toIsoDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.toString();
    }

    private static LocalDate parse(String value, String field) {
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("%s must use the format yyyy-MM-dd".formatted(field));
        }
    }
}
