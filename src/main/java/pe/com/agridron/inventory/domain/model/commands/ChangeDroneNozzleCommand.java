package pe.com.agridron.inventory.domain.model.commands;

import pe.com.agridron.inventory.domain.model.valueobjects.NozzleUnitState;

/**
 * Command to change the nozzle installed in a drone (DR-004).
 *
 * @param droneId      drone whose nozzle is changed
 * @param nozzleId     new nozzle to install
 * @param retiredState state in which the retired nozzle returns to the warehouse
 */
public record ChangeDroneNozzleCommand(Long droneId, Long nozzleId, NozzleUnitState retiredState) {

    public ChangeDroneNozzleCommand {
        if (droneId == null || droneId <= 0) {
            throw new IllegalArgumentException("droneId must be positive");
        }
        if (nozzleId == null || nozzleId <= 0) {
            throw new IllegalArgumentException("nozzleId must be positive");
        }
        if (retiredState == null) {
            throw new IllegalArgumentException("retiredState is required");
        }
    }
}
