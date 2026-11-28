package pe.com.agridron.inventory.domain.model.queries;

/**
 * Query to get a maintenance record by its id.
 *
 * @param maintenanceRecordId identifier, always positive
 */
public record GetMaintenanceRecordByIdQuery(Long maintenanceRecordId) {

    public GetMaintenanceRecordByIdQuery {
        if (maintenanceRecordId == null || maintenanceRecordId <= 0) {
            throw new IllegalArgumentException("maintenanceRecordId must be positive");
        }
    }
}
