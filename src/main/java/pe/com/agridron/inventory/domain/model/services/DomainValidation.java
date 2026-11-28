

package pe.com.agridron.inventory.domain.model.services;

import java.time.LocalDate;

/**
 * Small validations shared by the aggregates of Inventory & Resource Management.
 *
 * <p>It is the last barrier of the domain: if something invalid reaches this point, an
 * exception is thrown. Business rules are checked before in the command services and are
 * returned as {@code Result.failure(...)}.</p>
 */
public final class DomainValidation {

    private DomainValidation() {
    }

    /**
     * Validates a required text and returns it without leading or trailing spaces.
     */
    public static String requireText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("%s is required".formatted(field));
        }
        var normalized = value.trim();
        if (normalized.length() > maxLength) {
            throw new IllegalArgumentException(
                    "%s must have at most %d characters".formatted(field, maxLength));
        }
        return normalized;
    }

    /**
     * Validates a required and positive identifier.
     */
    public static Long requirePositive(Long value, String field) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("%s must be positive".formatted(field));
        }
        return value;
    }

    /**
     * Validates a required and positive decimal (liters, millimeters, etc.).
     */
    public static Double requirePositive(Double value, String field) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("%s must be positive".formatted(field));
        }
        return value;
    }

    /**
     * Validates a required decimal that cannot be negative (stock in liters, etc.).
     */
    public static Double requireNonNegative(Double value, String field) {
        if (value == null || value < 0) {
            throw new IllegalArgumentException("%s must not be negative".formatted(field));
        }
        return value;
    }

    /**
     * Validates a required date.
     */
    public static LocalDate requireDate(LocalDate value, String field) {
        if (value == null) {
            throw new IllegalArgumentException("%s is required".formatted(field));
        }
        return value;
    }

    /**
     * Validates an integer that cannot be negative.
     */
    public static int requireNonNegative(int value, String field) {
        if (value < 0) {
            throw new IllegalArgumentException("%s must not be negative".formatted(field));
        }
        return value;
    }

    /**
     * Validates an integer inside a closed range [min, max].
     */
    public static int requireBetween(int value, int min, int max, String field) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                    "%s must be between %d and %d".formatted(field, min, max));
        }
        return value;
    }

    /**
     * Returns the text without spaces, or {@code null} if it is empty (for optional fields).
     */
    public static String optionalText(String value, int maxLength, String field) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return requireText(value, field, maxLength);
    }
}