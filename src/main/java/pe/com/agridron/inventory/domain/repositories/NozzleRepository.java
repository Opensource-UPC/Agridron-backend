package pe.com.agridron.inventory.domain.repositories;


import pe.com.agridron.inventory.domain.model.aggregates.Nozzle;

import java.util.List;
import java.util.Optional;

/**
 * Repository port of the {@link Nozzle} aggregate.
 *
 * <p>It is a domain interface: it knows nothing about JPA. An adapter in
 * {@code infrastructure/persistence/jpa/adapters} implements it.</p>
 */
public interface NozzleRepository {

    Nozzle save(Nozzle nozzle);

    Optional<Nozzle> findById(Long id);

    List<Nozzle> findAll();

    boolean existsById(Long id);

    void deleteById(Long id);
}