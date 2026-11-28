package pe.com.agridron.inventory.application.queryservices;

import pe.com.agridron.inventory.domain.model.aggregates.DroneIncident;
import pe.com.agridron.inventory.domain.model.queries.GetAllDroneIncidentsQuery;
import pe.com.agridron.inventory.domain.model.queries.GetDroneIncidentByIdQuery;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;

/**
 * Queries for drone incidents.
 */
public interface DroneIncidentQueryService {

    /** Returns the incident, or {@code DRONE_INCIDENT_NOT_FOUND} if it does not exist. */
    Result<DroneIncident, ApplicationError> handle(GetDroneIncidentByIdQuery query);

    List<DroneIncident> handle(GetAllDroneIncidentsQuery query);
}
