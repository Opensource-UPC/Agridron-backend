package pe.com.agridron.inventory.infrastructure.persistence.jpa.assemblers;

import pe.com.agridron.inventory.domain.model.aggregates.DroneIncident;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.entities.DroneIncidentPersistenceEntity;

/**
 * Converts between the {@link DroneIncident} aggregate and its JPA row.
 */
public final class DroneIncidentPersistenceAssembler {

    private DroneIncidentPersistenceAssembler() {
    }

    public static DroneIncident toDomainFromPersistence(DroneIncidentPersistenceEntity entity) {
        if (entity == null) {
            return null;
        }
        return DroneIncident.reconstitute(
                entity.getId(),
                entity.getDroneId(),
                entity.getDescription(),
                entity.getReportedAt(),
                entity.getResolvedAt(),
                entity.getStatus(),
                entity.getRepairRecordId());
    }

    public static DroneIncidentPersistenceEntity toPersistenceFromDomain(DroneIncident droneIncident) {
        if (droneIncident == null) {
            return null;
        }
        var entity = new DroneIncidentPersistenceEntity(
                droneIncident.getDroneId(),
                droneIncident.getDescription(),
                droneIncident.getReportedAt(),
                droneIncident.getResolvedAt(),
                droneIncident.getStatus(),
                droneIncident.getRepairRecordId());
        entity.setId(droneIncident.getId());
        return entity;
    }

    /**
     * Copies the repair state of the aggregate into a row that already exists.
     */
    public static void copyToPersistence(DroneIncident droneIncident, DroneIncidentPersistenceEntity entity) {
        entity.updateResolution(
                droneIncident.getResolvedAt(),
                droneIncident.getStatus(),
                droneIncident.getRepairRecordId());
    }
}
