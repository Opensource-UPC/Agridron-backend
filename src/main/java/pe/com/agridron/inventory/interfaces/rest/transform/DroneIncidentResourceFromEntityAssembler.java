package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.aggregates.DroneIncident;
import pe.com.agridron.inventory.interfaces.rest.resources.DroneIncidentResource;

import java.util.Locale;

/**
 * Converts the {@link DroneIncident} aggregate into the output JSON. The status uses the
 * frontend format ({@code reported}, {@code resolved}).
 */
public final class DroneIncidentResourceFromEntityAssembler {

    private DroneIncidentResourceFromEntityAssembler() {
    }

    public static DroneIncidentResource toResourceFromEntity(DroneIncident droneIncident) {
        var status = droneIncident.getStatus().name().toLowerCase(Locale.ROOT);
        return new DroneIncidentResource(
                droneIncident.getId(),
                droneIncident.getDroneId(),
                droneIncident.getDescription(),
                DateResourceAssembler.toIsoDate(droneIncident.getReportedAt()),
                DateResourceAssembler.toIsoDate(droneIncident.getResolvedAt()),
                status,
                droneIncident.getRepairRecordId());
    }
}
