package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;
import pe.com.agridron.inventory.interfaces.rest.resources.MaintenanceRecordResource;

/**
 * Converts the {@link MaintenanceRecord} aggregate into the output JSON.
 */
public final class MaintenanceRecordResourceFromEntityAssembler {

    private MaintenanceRecordResourceFromEntityAssembler() {
    }

    public static MaintenanceRecordResource toResourceFromEntity(MaintenanceRecord maintenanceRecord) {
        return new MaintenanceRecordResource(
                maintenanceRecord.getId(),
                maintenanceRecord.getDroneId(),
                DateResourceAssembler.toIsoDate(maintenanceRecord.getDate()),
                MaintenanceTypeResourceAssembler.toResourceFromType(maintenanceRecord.getType()),
                maintenanceRecord.getDescription(),
                maintenanceRecord.getTechnician());
    }
}
