package pe.com.agridron.inventory.infrastructure.persistence.jpa.adapters;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;
import pe.com.agridron.inventory.domain.repositories.MaintenanceRecordRepository;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.assemblers.MaintenanceRecordPersistenceAssembler;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.repositories.MaintenanceRecordPersistenceRepository;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter that implements the {@link MaintenanceRecordRepository} domain port.
 */
@Repository
public class MaintenanceRecordRepositoryImpl implements MaintenanceRecordRepository {

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("id"));

    private final MaintenanceRecordPersistenceRepository maintenanceRecordPersistenceRepository;

    public MaintenanceRecordRepositoryImpl(
            MaintenanceRecordPersistenceRepository maintenanceRecordPersistenceRepository) {
        this.maintenanceRecordPersistenceRepository = maintenanceRecordPersistenceRepository;
    }

    /**
     * Creates the row of the record. History records are never updated.
     */
    @Override
    public MaintenanceRecord save(MaintenanceRecord maintenanceRecord) {
        var entity = MaintenanceRecordPersistenceAssembler.toPersistenceFromDomain(maintenanceRecord);
        var saved = maintenanceRecordPersistenceRepository.save(entity);
        return MaintenanceRecordPersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public Optional<MaintenanceRecord> findById(Long id) {
        return maintenanceRecordPersistenceRepository.findById(id)
                .map(MaintenanceRecordPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<MaintenanceRecord> findAll() {
        return maintenanceRecordPersistenceRepository.findAll(DEFAULT_SORT).stream()
                .map(MaintenanceRecordPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }
}
