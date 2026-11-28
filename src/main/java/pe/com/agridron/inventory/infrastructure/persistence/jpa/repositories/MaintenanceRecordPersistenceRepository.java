package pe.com.agridron.inventory.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.entities.MaintenanceRecordPersistenceEntity;

/**
 * Spring Data repository of the {@code maintenance_record} table.
 */
@Repository
public interface MaintenanceRecordPersistenceRepository
        extends JpaRepository<MaintenanceRecordPersistenceEntity, Long> {
}
