package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.commands.CreateMaintenanceRecordCommand;
import pe.com.agridron.inventory.interfaces.rest.resources.CreateMaintenanceRecordResource;

/**
 * Converts the input JSON into a {@link CreateMaintenanceRecordCommand}.
 */
public final class CreateMaintenanceRecordCommandFromResourceAssembler {

    private CreateMaintenanceRecordCommandFromResourceAssembler() {
    }

    public static CreateMaintenanceRecordCommand toCommandFromResource(CreateMaintenanceRecordResource resource) {
        return new CreateMaintenanceRecordCommand(
                resource.droneId(),
                DateResourceAssembler.toRequiredDate(resource.date(), "date"),
                MaintenanceTypeResourceAssembler.toTypeFromResource(resource.type()),
                resource.description(),
                resource.technician(),
                DateResourceAssembler.toOptionalDate(resource.nextMaintenanceDate(), "nextMaintenanceDate"));
    }
}
