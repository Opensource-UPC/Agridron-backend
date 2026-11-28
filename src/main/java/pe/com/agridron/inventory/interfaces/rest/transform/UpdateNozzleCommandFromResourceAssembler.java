package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.commands.UpdateNozzleCommand;
import pe.com.agridron.inventory.interfaces.rest.resources.UpdateNozzleResource;

/**
 * Converts the input JSON into a {@link UpdateNozzleCommand}.
 */
public final class UpdateNozzleCommandFromResourceAssembler {

    private UpdateNozzleCommandFromResourceAssembler() {
    }

    public static UpdateNozzleCommand toCommandFromResource(Long nozzleId, UpdateNozzleResource resource) {
        return new UpdateNozzleCommand(
                nozzleId,
                resource.type(),
                resource.diameterMm(),
                resource.goodUnits(),
                resource.wornUnits(),
                resource.damagedUnits());
    }
}
