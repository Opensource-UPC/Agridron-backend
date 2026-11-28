package pe.com.agridron.inventory.domain.repositories;

import pe.com.agridron.inventory.domain.model.aggregates.DroneIncident;
import pe.com.agridron.inventory.domain.model.valueobjects.IncidentStatus;

import java.util.List;
import java.util.Optional;

/**
 * Repository port of the {@link DroneIncident} aggregate.
 */
public interface DroneIncidentRepository {

    DroneIncident save(DroneIncident droneIncident);

    Optional<DroneIncident> findById(Long id);

    List<DroneIncident> findAll();

    boolean existsByDroneIdAndStatus(Long droneId, IncidentStatus status);
}
