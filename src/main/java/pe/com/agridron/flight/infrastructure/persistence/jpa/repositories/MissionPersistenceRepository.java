package pe.com.agridron.flight.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import pe.com.agridron.flight.domain.model.valueobjects.MissionStatus;
import pe.com.agridron.flight.infrastructure.persistence.jpa.entities.MissionPersistenceEntity;

import java.util.List;

/**
 * Spring Data JPA repository for mission persistence entities.
 */
@Repository
public interface MissionPersistenceRepository
        extends JpaRepository<MissionPersistenceEntity, Long>,
        JpaSpecificationExecutor<MissionPersistenceEntity> {

    boolean existsByParcelIdAndStatusIn(Long parcelId, List<MissionStatus> statuses);

    boolean existsByDroneIdAndStatusIn(Long droneId, List<MissionStatus> statuses);

    long countByParcelIdAndStatusIn(Long parcelId, List<MissionStatus> statuses);
}
