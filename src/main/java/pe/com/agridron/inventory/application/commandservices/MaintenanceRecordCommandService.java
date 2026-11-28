package pe.com.agridron.inventory.application.commandservices;

import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;
import pe.com.agridron.inventory.domain.model.commands.CreateMaintenanceRecordCommand;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Use cases that add records to the technical history of the drones.
 */
public interface MaintenanceRecordCommandService {

    /**
     * Registers a maintenance (DR-005). A preventive one also updates the service dates of the
     * drone and resets its flight hours.
     *
     * @return the created record, or an error if the drone does not exist or some data is invalid
     */
    Result<MaintenanceRecord, ApplicationError> handle(CreateMaintenanceRecordCommand command);
}
