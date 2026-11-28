package pe.com.agridron.inventory.domain.model.commands;

import java.time.LocalDate;

/**
 * Command to register the repair of a pending incident (DR-006).
 *
 * @param incidentId  incident to repair
 * @param date        repair date
 * @param description what was repaired
 * @param technician  responsible technician
 */
public record RegisterDroneRepairCommand(
        Long incidentId,
        LocalDate date,
        String description,
        String technician) {

    public RegisterDroneRepairCommand {
        if (incidentId == null || incidentId <= 0) {
            throw new IllegalArgumentException("incidentId must be positive");
        }
    }
}
