package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.commands.UpdateDroneCommand;
import pe.com.agridron.inventory.interfaces.rest.resources.UpdateDroneResource;

/**
 * Converts the input JSON into a {@link UpdateDroneCommand}.
 */
public final class UpdateDroneCommandFromResourceAssembler {

    private UpdateDroneCommandFromResourceAssembler() {
    }

    public static UpdateDroneCommand toCommandFromResource(Long droneId, UpdateDroneResource resource) {
        return new UpdateDroneCommand(
                droneId,
                resource.model(),
                resource.batteryLevel(),
                DroneStatusResourceAssembler.toStatusFromResource(resource.status()),
                resource.tankCapacityLiters(),
                DateResourceAssembler.toOptionalDate(resource.lastMaintenanceDate(), "lastMaintenanceDate"),
                DateResourceAssembler.toOptionalDate(resource.nextMaintenanceDate(), "nextMaintenanceDate"),
                resource.urlimg());
    }
}
