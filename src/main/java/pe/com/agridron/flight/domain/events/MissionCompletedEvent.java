package pe.com.agridron.flight.domain.events;

import pe.com.agridron.flight.domain.model.aggregates.Mission;

import java.math.BigDecimal;
import java.time.Instant;

/** Published when a mission transitions to COMPLETED. */
public record MissionCompletedEvent(
        Long missionId,
        Long parcelId,
        Long droneId,
        Instant completedAt,
        BigDecimal areaSprayedHectares) {

    public static MissionCompletedEvent from(Mission mission) {
        return new MissionCompletedEvent(
                mission.getId(),
                mission.getParcelId(),
                mission.getDroneId(),
                mission.getCompletedAt(),
                mission.getAreaSprayedHectares());
    }
}
