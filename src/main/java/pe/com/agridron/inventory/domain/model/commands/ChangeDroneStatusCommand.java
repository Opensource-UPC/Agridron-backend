package pe.com.agridron.inventory.domain.model.commands;

import pe.com.agridron.inventory.domain.model.valueobjects.DroneStatus;

/**
 * Command to change only the operational status of a drone.
 *
 * @param droneId drone that changes its status
 * @param status  new status
 */
public record ChangeDroneStatusCommand(Long droneId, DroneStatus status) {

    public ChangeDroneStatusCommand {
        if (droneId == null || droneId <= 0) {
            throw new IllegalArgumentException("droneId must be positive");
        }
        if (status == null) {
            throw new IllegalArgumentException("status is required");
        }
    }
}
