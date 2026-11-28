package pe.com.agridron.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Output JSON of a drone incident. It has the same fields that the frontend uses.
 */
@Schema(name = "DroneIncidentResponse", description = "Drone incident information")
public record DroneIncidentResource(
        @Schema(description = "Incident identifier", example = "1")
        Long id,

        @Schema(description = "Drone with the failure", example = "1")
        Long droneId,

        @Schema(description = "Failure description")
        String description,

        @Schema(description = "Report date (yyyy-MM-dd)", example = "2026-11-20")
        String reportedAt,

        @Schema(description = "Repair date (yyyy-MM-dd) or null", example = "2026-11-28")
        String resolvedAt,

        @Schema(description = "Incident status",
                allowableValues = {"reported", "resolved"},
                example = "reported")
        String status,

        @Schema(description = "Corrective maintenance that documents the repair, or null", example = "4")
        Long repairRecordId) {
}
