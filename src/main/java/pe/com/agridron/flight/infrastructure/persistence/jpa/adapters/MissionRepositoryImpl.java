package pe.com.agridron.flight.infrastructure.persistence.jpa.adapters;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import pe.com.agridron.flight.domain.model.aggregates.Mission;
import pe.com.agridron.flight.domain.model.queries.MissionSearchCriteria;
import pe.com.agridron.flight.domain.model.valueobjects.MissionStatus;
import pe.com.agridron.flight.domain.repositories.MissionRepository;
import pe.com.agridron.flight.infrastructure.persistence.jpa.assemblers.MissionPersistenceAssembler;
import pe.com.agridron.flight.infrastructure.persistence.jpa.repositories.MissionPersistenceRepository;
import pe.com.agridron.flight.infrastructure.persistence.jpa.specifications.MissionSpecifications;
import pe.com.agridron.shared.infrastructure.events.DomainEventPublisher;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter for the mission repository port.
 */
@Repository
public class MissionRepositoryImpl implements MissionRepository {

    private static final Sort DEFAULT_SORT = Sort.by(
            Sort.Order.desc("scheduledAt"),
            Sort.Order.asc("id"));

    private static final List<MissionStatus> ACTIVE_STATUSES =
            List.of(MissionStatus.SCHEDULED, MissionStatus.IN_PROGRESS);

    private final MissionPersistenceRepository missionPersistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public MissionRepositoryImpl(
            MissionPersistenceRepository missionPersistenceRepository,
            DomainEventPublisher domainEventPublisher) {
        this.missionPersistenceRepository = missionPersistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public Mission save(Mission mission) {
        var isNew = mission.getId() == null;
        var entity = isNew
                ? MissionPersistenceAssembler.toPersistenceFromDomain(mission)
                : missionPersistenceRepository.findById(mission.getId())
                        .orElseGet(() -> MissionPersistenceAssembler.toPersistenceFromDomain(mission));

        if (!isNew) {
            MissionPersistenceAssembler.copyToPersistence(mission, entity);
        }

        var savedEntity = missionPersistenceRepository.save(entity);
        var savedMission = MissionPersistenceAssembler.toDomainFromPersistence(savedEntity);

        if (isNew) {
            savedMission.onCreated();
            domainEventPublisher.publishAndClearEvents(savedMission);
        }
        domainEventPublisher.publishAndClearEvents(mission);
        return savedMission;
    }

    @Override
    public Optional<Mission> findById(Long id) {
        return missionPersistenceRepository.findById(id)
                .map(MissionPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Mission> search(MissionSearchCriteria criteria) {
        var specification = MissionSpecifications.withCriteria(criteria);
        if (!criteria.paged()) {
            return missionPersistenceRepository.findAll(specification, DEFAULT_SORT).stream()
                    .map(MissionPersistenceAssembler::toDomainFromPersistence)
                    .toList();
        }

        int page = criteria.page() != null ? criteria.page() : 0;
        int size = criteria.size() != null ? criteria.size() : 20;
        return missionPersistenceRepository
                .findAll(specification, PageRequest.of(page, size, DEFAULT_SORT))
                .stream()
                .map(MissionPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public boolean existsActiveMissionForParcel(Long parcelId) {
        return missionPersistenceRepository.existsByParcelIdAndStatusIn(parcelId, ACTIVE_STATUSES);
    }

    @Override
    public boolean existsActiveMissionForDrone(Long droneId) {
        return missionPersistenceRepository.existsByDroneIdAndStatusIn(droneId, ACTIVE_STATUSES);
    }

    @Override
    public long countByParcelIdAndStatusIn(Long parcelId, List<MissionStatus> statuses) {
        return missionPersistenceRepository.countByParcelIdAndStatusIn(parcelId, statuses);
    }
}
