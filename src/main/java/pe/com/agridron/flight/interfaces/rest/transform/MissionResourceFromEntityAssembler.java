package pe.com.agridron.flight.interfaces.rest.transform;

import pe.com.agridron.flight.domain.model.aggregates.Mission;
import pe.com.agridron.flight.interfaces.rest.resources.MissionResource;

/**
 * Converts a {@link Mission} aggregate into a {@link MissionResource} DTO.
 */
public final class MissionResourceFromEntityAssembler {

    private MissionResourceFromEntityAssembler() {
    }

    public static MissionResource toResourceFromEntity(Mission mission) {
        return new MissionResource(
                mission.getId(),
                mission.getParcelId(),
                mission.getDroneId(),
                mission.getNozzleId(),
                mission.getTitle(),
                mission.getDescription(),
                mission.getScheduledAt(),
                mission.getStartedAt(),
                mission.getCompletedAt(),
                mission.getAreaSprayedHectares(),
                mission.getIncidentDescription(),
                mission.getStatus());
    }
}
