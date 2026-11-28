package pe.com.agridron.inventory.application.commandservices;

import pe.com.agridron.inventory.domain.model.aggregates.DroneIncident;
import pe.com.agridron.inventory.domain.model.commands.RegisterDroneRepairCommand;
import pe.com.agridron.inventory.domain.model.commands.ReportDroneIncidentCommand;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Use cases for drone failures (DR-006).
 */
public interface DroneIncidentCommandService {

    /**
     * Reports a failure and takes the drone out of service.
     *
     * @return the created incident, or an error if the drone does not exist, is already out
     *         of service or already has a pending incident
     */
    Result<DroneIncident, ApplicationError> handle(ReportDroneIncidentCommand command);

    /**
     * Registers the repair: creates the corrective maintenance, closes the incident and sets
     * the drone available again.
     *
     * @return the repaired incident, or an error if it does not exist, was already repaired or
     *         some data is invalid
     */
    Result<DroneIncident, ApplicationError> handle(RegisterDroneRepairCommand command);
}
