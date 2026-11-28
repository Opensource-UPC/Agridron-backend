package pe.com.agridron.inventory.infrastructure.persistence.jpa.repositories;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.entities.NozzlePersistenceEntity;

/**
 * Spring Data repository of the {@code nozzle} table.
 */
@Repository
public interface NozzlePersistenceRepository extends JpaRepository<NozzlePersistenceEntity, Long> {
}