package pe.com.agridron.inventory.application.internal.queryservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.agridron.inventory.application.queryservices.DroneIncidentQueryService;
import pe.com.agridron.inventory.domain.model.aggregates.DroneIncident;
import pe.com.agridron.inventory.domain.model.queries.GetAllDroneIncidentsQuery;
import pe.com.agridron.inventory.domain.model.queries.GetDroneIncidentByIdQuery;
import pe.com.agridron.inventory.domain.repositories.DroneIncidentRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;

/**
 * Implementation of the queries for drone incidents.
 */
@Service
@Transactional(readOnly = true)
public class DroneIncidentQueryServiceImpl implements DroneIncidentQueryService {

    private final DroneIncidentRepository droneIncidentRepository;

    public DroneIncidentQueryServiceImpl(DroneIncidentRepository droneIncidentRepository) {
        this.droneIncidentRepository = droneIncidentRepository;
    }

    @Override
    public Result<DroneIncident, ApplicationError> handle(GetDroneIncidentByIdQuery query) {
        var incident = droneIncidentRepository.findById(query.droneIncidentId());
        if (incident.isEmpty()) {
            return Result.failure(ApplicationError.notFound(
                    "Drone incident",
                    String.valueOf(query.droneIncidentId())));
        }
        return Result.success(incident.get());
    }

    @Override
    public List<DroneIncident> handle(GetAllDroneIncidentsQuery query) {
        return droneIncidentRepository.findAll();
    }
}
