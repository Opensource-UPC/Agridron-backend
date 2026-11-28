package pe.com.agridron.inventory.domain.model.commands;

import pe.com.agridron.inventory.domain.model.valueobjects.MaintenanceType;

import java.time.LocalDate;

/**
 * Command to register a maintenance in the history of a drone (DR-005).
 *
 * @param droneId             drone that received the maintenance
 * @param date                maintenance date, not in the future
 * @param type                preventive or corrective
 * @param description         work done
 * @param technician          responsible technician
 * @param nextMaintenanceDate next service, only used by the preventive one (optional)
 */
public record CreateMaintenanceRecordCommand(
        Long droneId,
        LocalDate date,
        MaintenanceType type,
        String description,
        String technician,
        LocalDate nextMaintenanceDate) {

    public CreateMaintenanceRecordCommand {
        if (droneId == null || droneId <= 0) {
            throw new IllegalArgumentException("droneId must be positive");
        }
    }
}
