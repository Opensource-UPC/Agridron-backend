package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.valueobjects.NozzleUnitState;

import java.util.Locale;

/**
 * Converts the state of a retired nozzle from the frontend format
 * ({@code good}, {@code worn}, {@code damaged}) to {@link NozzleUnitState}.
 */
public final class NozzleUnitStateResourceAssembler {

    private NozzleUnitStateResourceAssembler() {
    }

    /**
     * @throws IllegalArgumentException if the state does not exist
     */
    public static NozzleUnitState toStateFromResource(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("retiredState is required");
        }
        var normalized = value.trim().toUpperCase(Locale.ROOT);
        try {
            return NozzleUnitState.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("retiredState must be one of: good, worn, damaged");
        }
    }
}
