package pe.com.agridron.flight.infrastructure.persistence.jpa.assemblers;

import pe.com.agridron.flight.domain.model.aggregates.Mission;
import pe.com.agridron.flight.infrastructure.persistence.jpa.entities.MissionPersistenceEntity;

/**
 * Static assembler between the Mission aggregate and its JPA entity.
 */
public final class MissionPersistenceAssembler {

    private MissionPersistenceAssembler() {
    }

    /**
     * Rebuilds the Mission aggregate from its persisted state.
     */
    public static Mission toDomainFromPersistence(MissionPersistenceEntity entity) {
        if (entity == null) {
            return null;
        }
        return Mission.reconstitute(
                entity.getId(),
                entity.getParcelId(),
                entity.getDroneId(),
                entity.getNozzleId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getScheduledAt(),
                entity.getStartedAt(),
                entity.getCompletedAt(),
                entity.getAreaSprayedHectares(),
                entity.getIncidentDescription(),
                entity.getStatus());
    }

    /**
     * Builds a new persistence entity from the aggregate (for inserts).
     */
    public static MissionPersistenceEntity toPersistenceFromDomain(Mission mission) {
        if (mission == null) {
            return null;
        }
        return new MissionPersistenceEntity(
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

    /**
     * Copies mutable state from the aggregate into an existing entity (for updates).
     */
    public static void copyToPersistence(Mission mission, MissionPersistenceEntity entity) {
        entity.update(
                mission.getStartedAt(),
                mission.getCompletedAt(),
                mission.getAreaSprayedHectares(),
                mission.getIncidentDescription(),
                mission.getStatus());
    }
}
