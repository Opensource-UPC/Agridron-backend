package pe.com.agridron.flight.domain.model.queries;

import pe.com.agridron.flight.domain.model.valueobjects.MissionStatus;

import java.time.Instant;

/**
 * Search criteria for mission list queries.
 *
 * <p>All fields are optional. When multiple filters are provided they are combined with AND.</p>
 *
 * @param parcelId   filter by parcel
 * @param droneId    filter by drone
 * @param status     filter by mission status
 * @param fromDate   inclusive lower bound on scheduledAt
 * @param toDate     inclusive upper bound on scheduledAt
 * @param page       zero-based page index (null = all results)
 * @param size       page size (null = all results)
 */
public record MissionSearchCriteria(
        Long parcelId,
        Long droneId,
        MissionStatus status,
        Instant fromDate,
        Instant toDate,
        Integer page,
        Integer size) {

    /** Whether the caller requested a paged response. */
    public boolean paged() {
        return page != null || size != null;
    }
}
