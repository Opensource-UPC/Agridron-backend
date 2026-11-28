package pe.com.agridron.inventory.application.queryservices;

import pe.com.agridron.inventory.domain.model.aggregates.Drone;
import pe.com.agridron.inventory.domain.model.queries.GetAllDronesQuery;
import pe.com.agridron.inventory.domain.model.queries.GetDroneByIdQuery;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;

/**
 * Consultas sobre drones.
 */
public interface DroneQueryService {

    /** Returns the drone, or {@code DRONE_NOT_FOUND} if it does not exist. */
    Result<Drone, ApplicationError> handle(GetDroneByIdQuery query);

    List<Drone> handle(GetAllDronesQuery query);
}