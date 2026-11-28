package pe.com.agridron.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Output JSON of a technical history record. It has the same fields that the frontend uses.
 */
@Schema(name = "MaintenanceRecordResponse", description = "Maintenance record information")
public record MaintenanceRecordResource(
        @Schema(description = "Maintenance record identifier", example = "1")
        Long id,

        @Schema(description = "Drone that received the maintenance", example = "1")
        Long droneId,

        @Schema(description = "Maintenance date (yyyy-MM-dd)", example = "2026-11-28")
        String date,

        @Schema(description = "Maintenance type",
                allowableValues = {"preventive", "corrective"},
                example = "preventive")
        String type,

        @Schema(description = "Work done")
        String description,

        @Schema(description = "Responsible technician", example = "Carlos Rojas")
        String technician) {
}
