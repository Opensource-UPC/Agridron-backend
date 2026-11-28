package pe.com.agridron.inventory.infrastructure.persistence.jpa.adapters;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import pe.com.agridron.inventory.domain.model.aggregates.DroneIncident;
import pe.com.agridron.inventory.domain.model.valueobjects.IncidentStatus;
import pe.com.agridron.inventory.domain.repositories.DroneIncidentRepository;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.assemblers.DroneIncidentPersistenceAssembler;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.entities.DroneIncidentPersistenceEntity;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.repositories.DroneIncidentPersistenceRepository;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter that implements the {@link DroneIncidentRepository} domain port.
 */
@Repository
public class DroneIncidentRepositoryImpl implements DroneIncidentRepository {

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("id"));

    private final DroneIncidentPersistenceRepository droneIncidentPersistenceRepository;

    public DroneIncidentRepositoryImpl(DroneIncidentPersistenceRepository droneIncidentPersistenceRepository) {
        this.droneIncidentPersistenceRepository = droneIncidentPersistenceRepository;
    }

    /**
     * If it is new, it creates the row. If it already exists, it loads the row and copies the
     * repair state into it (this keeps created_at and version, and optimistic locking works).
     */
    @Override
    public DroneIncident save(DroneIncident droneIncident) {
        DroneIncidentPersistenceEntity entity;
        var existingEntity = droneIncident.getId() == null
                ? Optional.<DroneIncidentPersistenceEntity>empty()
                : droneIncidentPersistenceRepository.findById(droneIncident.getId());

        if (existingEntity.isPresent()) {
            entity = existingEntity.get();
            DroneIncidentPersistenceAssembler.copyToPersistence(droneIncident, entity);
        } else {
            entity = DroneIncidentPersistenceAssembler.toPersistenceFromDomain(droneIncident);
        }

        var saved = droneIncidentPersistenceRepository.save(entity);
        return DroneIncidentPersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public Optional<DroneIncident> findById(Long id) {
        return droneIncidentPersistenceRepository.findById(id)
                .map(DroneIncidentPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<DroneIncident> findAll() {
        return droneIncidentPersistenceRepository.findAll(DEFAULT_SORT).stream()
                .map(DroneIncidentPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public boolean existsByDroneIdAndStatus(Long droneId, IncidentStatus status) {
        return droneIncidentPersistenceRepository.existsByDroneIdAndStatus(droneId, status);
    }
}
