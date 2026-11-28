package pe.com.agridron.inventory.domain.repositories;

import pe.com.agridron.inventory.domain.model.aggregates.Agrochemical;

import java.util.List;
import java.util.Optional;

/**
 * Repository port of the {@link Agrochemical} aggregate.
 */
public interface AgrochemicalRepository {

    Agrochemical save(Agrochemical agrochemical);

    Optional<Agrochemical> findById(Long id);

    List<Agrochemical> findAll();

    boolean existsById(Long id);

    void deleteById(Long id);
}
