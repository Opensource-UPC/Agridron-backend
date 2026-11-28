package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.commands.ChangeDroneStatusCommand;
import pe.com.agridron.inventory.interfaces.rest.resources.ChangeDroneStatusResource;

/**
 * Converts the input JSON into a {@link ChangeDroneStatusCommand}.
 */
public final class ChangeDroneStatusCommandFromResourceAssembler {

    private ChangeDroneStatusCommandFromResourceAssembler() {
    }

    public static ChangeDroneStatusCommand toCommandFromResource(Long droneId, ChangeDroneStatusResource resource) {
        return new ChangeDroneStatusCommand(
                droneId,
                DroneStatusResourceAssembler.toStatusFromResource(resource.status()));
    }
}
