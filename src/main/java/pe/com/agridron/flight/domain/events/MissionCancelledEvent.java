package pe.com.agridron.flight.domain.events;

import pe.com.agridron.flight.domain.model.aggregates.Mission;

/** Published when a mission is cancelled. */
public record MissionCancelledEvent(
        Long missionId,
        Long parcelId,
        Long droneId) {

    public static MissionCancelledEvent from(Mission mission) {
        return new MissionCancelledEvent(
                mission.getId(),
                mission.getParcelId(),
                mission.getDroneId());
    }
}
