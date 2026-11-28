package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.commands.ReportDroneIncidentCommand;
import pe.com.agridron.inventory.interfaces.rest.resources.ReportDroneIncidentResource;

/**
 * Converts the input JSON into a {@link ReportDroneIncidentCommand}.
 */
public final class ReportDroneIncidentCommandFromResourceAssembler {

    private ReportDroneIncidentCommandFromResourceAssembler() {
    }

    public static ReportDroneIncidentCommand toCommandFromResource(ReportDroneIncidentResource resource) {
        return new ReportDroneIncidentCommand(resource.droneId(), resource.description());
    }
}
