package pe.com.agridron.inventory.domain.repositories;

import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;

import java.util.List;
import java.util.Optional;

/**
 * Repository port of the {@link MaintenanceRecord} aggregate.
 *
 * <p>It has no delete operation because the technical history is never deleted.</p>
 */
public interface MaintenanceRecordRepository {

    MaintenanceRecord save(MaintenanceRecord maintenanceRecord);

    Optional<MaintenanceRecord> findById(Long id);

    List<MaintenanceRecord> findAll();
}
