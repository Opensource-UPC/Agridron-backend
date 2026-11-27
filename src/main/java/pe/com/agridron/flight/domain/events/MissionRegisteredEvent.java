package pe.com.agridron.flight.domain.events;

import pe.com.agridron.flight.domain.model.aggregates.Mission;

import java.time.Instant;

/**
 * Published when a new mission is created (after the id is assigned).
 */
public record MissionRegisteredEvent(
        Long missionId,
        Long parcelId,
        Long droneId,
        Long nozzleId,
        Instant scheduledAt) {

    public static MissionRegisteredEvent from(Mission mission) {
        return new MissionRegisteredEvent(
                mission.getId(),
                mission.getParcelId(),
                mission.getDroneId(),
                mission.getNozzleId(),
                mission.getScheduledAt());
    }
}
