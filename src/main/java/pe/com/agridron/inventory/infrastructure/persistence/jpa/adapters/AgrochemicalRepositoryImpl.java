package pe.com.agridron.inventory.infrastructure.persistence.jpa.adapters;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import pe.com.agridron.inventory.domain.model.aggregates.Agrochemical;
import pe.com.agridron.inventory.domain.repositories.AgrochemicalRepository;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.assemblers.AgrochemicalPersistenceAssembler;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.entities.AgrochemicalPersistenceEntity;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.repositories.AgrochemicalPersistenceRepository;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter that implements the {@link AgrochemicalRepository} domain port.
 */
@Repository
public class AgrochemicalRepositoryImpl implements AgrochemicalRepository {

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("id"));

    private final AgrochemicalPersistenceRepository agrochemicalPersistenceRepository;

    public AgrochemicalRepositoryImpl(AgrochemicalPersistenceRepository agrochemicalPersistenceRepository) {
        this.agrochemicalPersistenceRepository = agrochemicalPersistenceRepository;
    }

    /**
     * If it is new, it creates the row. If it already exists, it loads the row and copies the
     * state of the aggregate into it (this keeps created_at and version, and optimistic locking works).
     */
    @Override
    public Agrochemical save(Agrochemical agrochemical) {
        AgrochemicalPersistenceEntity entity;
        var existingEntity = agrochemical.getId() == null
                ? Optional.<AgrochemicalPersistenceEntity>empty()
                : agrochemicalPersistenceRepository.findById(agrochemical.getId());

        if (existingEntity.isPresent()) {
            entity = existingEntity.get();
            AgrochemicalPersistenceAssembler.copyToPersistence(agrochemical, entity);
        } else {
            entity = AgrochemicalPersistenceAssembler.toPersistenceFromDomain(agrochemical);
        }

        var saved = agrochemicalPersistenceRepository.save(entity);
        return AgrochemicalPersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public Optional<Agrochemical> findById(Long id) {
        return agrochemicalPersistenceRepository.findById(id)
                .map(AgrochemicalPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Agrochemical> findAll() {
        return agrochemicalPersistenceRepository.findAll(DEFAULT_SORT).stream()
                .map(AgrochemicalPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public boolean existsById(Long id) {
        return agrochemicalPersistenceRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        agrochemicalPersistenceRepository.deleteById(id);
    }
}
