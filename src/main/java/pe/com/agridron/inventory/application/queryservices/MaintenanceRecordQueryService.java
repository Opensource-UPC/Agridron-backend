package pe.com.agridron.inventory.application.queryservices;

import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;
import pe.com.agridron.inventory.domain.model.queries.GetAllMaintenanceRecordsQuery;
import pe.com.agridron.inventory.domain.model.queries.GetMaintenanceRecordByIdQuery;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;

/**
 * Queries for the technical history of the drones.
 */
public interface MaintenanceRecordQueryService {

    /** Returns the record, or {@code MAINTENANCE_NOT_FOUND} if it does not exist. */
    Result<MaintenanceRecord, ApplicationError> handle(GetMaintenanceRecordByIdQuery query);

    List<MaintenanceRecord> handle(GetAllMaintenanceRecordsQuery query);
}
