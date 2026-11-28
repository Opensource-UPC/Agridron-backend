package pe.com.agridron.inventory.domain.repositories;


import pe.com.agridron.inventory.domain.model.aggregates.Drone;

import java.util.List;
import java.util.Optional;

/**
 * Repository port of the {@link Drone} aggregate.
 *
 * <p>It is a domain interface: it knows nothing about JPA. An adapter in
 * {@code infrastructure/persistence/jpa/adapters} implements it.</p>
 */
public interface DroneRepository {

    Drone save(Drone drone);

    Optional<Drone> findById(Long id);

    List<Drone> findAll();

    boolean existsById(Long id);

    boolean existsBySerialNumber(String serialNumber);

    boolean existsByNozzleId(Long nozzleId);

    void deleteById(Long id);
}