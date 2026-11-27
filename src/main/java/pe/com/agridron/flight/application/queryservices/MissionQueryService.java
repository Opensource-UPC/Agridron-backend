package pe.com.agridron.flight.application.queryservices;

import pe.com.agridron.flight.domain.model.aggregates.Mission;
import pe.com.agridron.flight.domain.model.queries.GetMissionByIdQuery;
import pe.com.agridron.flight.domain.model.queries.MissionSearchCriteria;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;

/**
 * Application service that handles mission read queries.
 */
public interface MissionQueryService {

    /**
     * Retrieves a mission by its identifier.
     *
     * @param query the query
     * @return the mission or a not-found error
     */
    Result<Mission, ApplicationError> handle(GetMissionByIdQuery query);

    /**
     * Searches missions by the given criteria.
     *
     * @param criteria the search criteria
     * @return the matching missions (possibly empty)
     */
    List<Mission> handle(MissionSearchCriteria criteria);
}
