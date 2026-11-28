package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.commands.ChangeDroneNozzleCommand;
import pe.com.agridron.inventory.interfaces.rest.resources.ChangeDroneNozzleResource;

/**
 * Converts the input JSON into a {@link ChangeDroneNozzleCommand}.
 */
public final class ChangeDroneNozzleCommandFromResourceAssembler {

    private ChangeDroneNozzleCommandFromResourceAssembler() {
    }

    public static ChangeDroneNozzleCommand toCommandFromResource(Long droneId, ChangeDroneNozzleResource resource) {
        return new ChangeDroneNozzleCommand(
                droneId,
                resource.nozzleId(),
                NozzleUnitStateResourceAssembler.toStateFromResource(resource.retiredState()));
    }
}
