package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.valueobjects.MaintenanceType;

import java.util.Locale;

/**
 * Converts {@link MaintenanceType} to the frontend format and back:
 * {@code PREVENTIVE} <-> {@code preventive}, {@code CORRECTIVE} <-> {@code corrective}.
 */
public final class MaintenanceTypeResourceAssembler {

    private MaintenanceTypeResourceAssembler() {
    }

    public static String toResourceFromType(MaintenanceType type) {
        return type.name().toLowerCase(Locale.ROOT);
    }

    /**
     * @throws IllegalArgumentException if the type does not exist
     */
    public static MaintenanceType toTypeFromResource(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("type is required");
        }
        var normalized = value.trim().toUpperCase(Locale.ROOT);
        try {
            return MaintenanceType.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("type must be one of: preventive, corrective");
        }
    }
}
