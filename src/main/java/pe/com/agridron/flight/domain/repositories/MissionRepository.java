package pe.com.agridron.flight.domain.repositories;

import pe.com.agridron.flight.domain.model.aggregates.Mission;
import pe.com.agridron.flight.domain.model.queries.MissionSearchCriteria;
import pe.com.agridron.flight.domain.model.valueobjects.MissionStatus;

import java.util.List;
import java.util.Optional;

/**
 * Domain repository port for Mission aggregates.
 */
public interface MissionRepository {

    /**
     * Persists a new or existing mission and publishes its domain events.
     *
     * @param mission the mission to save
     * @return the saved mission (with identity assigned for new entities)
     */
    Mission save(Mission mission);

    /**
     * Retrieves a mission by its identifier.
     *
     * @param id the mission identifier
     * @return an optional containing the mission, or empty if not found
     */
    Optional<Mission> findById(Long id);

    /**
     * Returns all missions that match the given search criteria.
     *
     * @param criteria the search filters
     * @return matching missions, ordered by scheduledAt descending then id
     */
    List<Mission> search(MissionSearchCriteria criteria);

    /**
     * Returns {@code true} when the parcel has at least one active mission
     * (status IN_PROGRESS or SCHEDULED).
     *
     * @param parcelId the parcel identifier
     */
    boolean existsActiveMissionForParcel(Long parcelId);

    /**
     * Returns {@code true} when the drone has at least one active mission.
     *
     * @param droneId the drone identifier
     */
    boolean existsActiveMissionForDrone(Long droneId);

    /**
     * Counts how many missions exist for a parcel with any of the given statuses.
     *
     * @param parcelId the parcel identifier
     * @param statuses the statuses to filter by
     * @return the count
     */
    long countByParcelIdAndStatusIn(Long parcelId, List<MissionStatus> statuses);
}
