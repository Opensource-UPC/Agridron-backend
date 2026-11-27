package pe.com.agridron.flight.domain.events;

import pe.com.agridron.flight.domain.model.aggregates.Mission;

import java.time.Instant;

/** Published when a mission transitions to IN_PROGRESS. */
public record MissionStartedEvent(
        Long missionId,
        Long parcelId,
        Long droneId,
        Instant startedAt) {

    public static MissionStartedEvent from(Mission mission) {
        return new MissionStartedEvent(
                mission.getId(),
                mission.getParcelId(),
                mission.getDroneId(),
                mission.getStartedAt());
    }
}
