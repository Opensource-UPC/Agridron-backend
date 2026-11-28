package pe.com.agridron.inventory.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.com.agridron.inventory.domain.model.valueobjects.IncidentStatus;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.entities.DroneIncidentPersistenceEntity;

/**
 * Spring Data repository of the {@code drone_incident} table.
 */
@Repository
public interface DroneIncidentPersistenceRepository extends JpaRepository<DroneIncidentPersistenceEntity, Long> {

    boolean existsByDroneIdAndStatus(Long droneId, IncidentStatus status);
}
