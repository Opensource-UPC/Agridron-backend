package pe.com.agridron.flight.domain.events;

import pe.com.agridron.flight.domain.model.aggregates.Mission;

/** Published when an incident is reported on a mission. */
public record MissionIncidentReportedEvent(
        Long missionId,
        Long parcelId,
        String incidentDescription) {

    public static MissionIncidentReportedEvent from(Mission mission) {
        return new MissionIncidentReportedEvent(
                mission.getId(),
                mission.getParcelId(),
                mission.getIncidentDescription());
    }
}
