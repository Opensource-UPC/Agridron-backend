package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.commands.RegisterDroneRepairCommand;
import pe.com.agridron.inventory.interfaces.rest.resources.RegisterDroneRepairResource;

/**
 * Converts the input JSON into a {@link RegisterDroneRepairCommand}.
 */
public final class RegisterDroneRepairCommandFromResourceAssembler {

    private RegisterDroneRepairCommandFromResourceAssembler() {
    }

    public static RegisterDroneRepairCommand toCommandFromResource(Long incidentId,
                                                                   RegisterDroneRepairResource resource) {
        return new RegisterDroneRepairCommand(
                incidentId,
                DateResourceAssembler.toRequiredDate(resource.date(), "date"),
                resource.description(),
                resource.technician());
    }
}
