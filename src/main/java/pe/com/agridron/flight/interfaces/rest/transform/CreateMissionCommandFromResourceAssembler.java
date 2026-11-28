package pe.com.agridron.flight.interfaces.rest.transform;

import pe.com.agridron.flight.domain.model.aggregates.Mission;
import pe.com.agridron.flight.domain.model.commands.CreateMissionCommand;
import pe.com.agridron.flight.interfaces.rest.resources.CreateMissionResource;

/**
 * Converts a {@link CreateMissionResource} into a {@link CreateMissionCommand}.
 */
public final class CreateMissionCommandFromResourceAssembler {

    private CreateMissionCommandFromResourceAssembler() {
    }

    public static CreateMissionCommand toCommandFromResource(CreateMissionResource resource) {
        return new CreateMissionCommand(
                resource.parcelId(),
                resource.droneId(),
                resource.nozzleId(),
                resource.title(),
                resource.description(),
                resource.scheduledAt());
    }
}
