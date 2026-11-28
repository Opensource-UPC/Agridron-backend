package pe.com.agridron.inventory.domain.model.commands;

/**
 * Command to report a mechanical failure on a drone (DR-006).
 *
 * @param droneId     drone with the failure
 * @param description failure description
 */
public record ReportDroneIncidentCommand(Long droneId, String description) {

    public ReportDroneIncidentCommand {
        if (droneId == null || droneId <= 0) {
            throw new IllegalArgumentException("droneId must be positive");
        }
    }
}
