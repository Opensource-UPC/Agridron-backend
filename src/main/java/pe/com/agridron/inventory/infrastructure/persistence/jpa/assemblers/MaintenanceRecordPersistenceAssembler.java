package pe.com.agridron.inventory.infrastructure.persistence.jpa.assemblers;

import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.entities.MaintenanceRecordPersistenceEntity;

/**
 * Converts between the {@link MaintenanceRecord} aggregate and its JPA row.
 */
public final class MaintenanceRecordPersistenceAssembler {

    private MaintenanceRecordPersistenceAssembler() {
    }

    public static MaintenanceRecord toDomainFromPersistence(MaintenanceRecordPersistenceEntity entity) {
        if (entity == null) {
            return null;
        }
        return MaintenanceRecord.reconstitute(
                entity.getId(),
                entity.getDroneId(),
                entity.getDate(),
                entity.getType(),
                entity.getDescription(),
                entity.getTechnician());
    }

    public static MaintenanceRecordPersistenceEntity toPersistenceFromDomain(MaintenanceRecord maintenanceRecord) {
        if (maintenanceRecord == null) {
            return null;
        }
        var entity = new MaintenanceRecordPersistenceEntity(
                maintenanceRecord.getDroneId(),
                maintenanceRecord.getDate(),
                maintenanceRecord.getType(),
                maintenanceRecord.getDescription(),
                maintenanceRecord.getTechnician());
        entity.setId(maintenanceRecord.getId());
        return entity;
    }
}
