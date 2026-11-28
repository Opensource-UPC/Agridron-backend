package pe.com.agridron.inventory.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.entities.AgrochemicalPersistenceEntity;

/**
 * Spring Data repository of the {@code agrochemical} table.
 */
@Repository
public interface AgrochemicalPersistenceRepository extends JpaRepository<AgrochemicalPersistenceEntity, Long> {
}
