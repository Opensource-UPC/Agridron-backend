package pe.com.agridron.inventory.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Input JSON to register a maintenance (DR-005).
 *
 * <p>{@code nextMaintenanceDate} is required for a preventive maintenance and ignored for a corrective one.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "CreateMaintenanceRecordRequest", description = "Data required to register a maintenance")
public record CreateMaintenanceRecordResource(
        @Schema(description = "Drone that received the maintenance", example = "1")
        @NotNull(message = "is required")
        @Positive(message = "must be a positive number")
        Long droneId,

        @Schema(description = "Maintenance date (yyyy-MM-dd), not in the future", example = "2026-11-28")
        @NotBlank(message = "is required")
        String date,

        @Schema(description = "Maintenance type",
                allowableValues = {"preventive", "corrective"},
                example = "preventive")
        @NotBlank(message = "is required")
        String type,

        @Schema(description = "Work done", example = "Cambio de hélices y calibración de sensores")
        @NotBlank(message = "is required")
        @Size(max = 500, message = "must have at most 500 characters")
        String description,

        @Schema(description = "Responsible technician", example = "Carlos Rojas")
        @NotBlank(message = "is required")
        @Size(max = 120, message = "must have at most 120 characters")
        String technician,

        @Schema(description = "Next service date (yyyy-MM-dd), required for a preventive maintenance",
                example = "2027-02-28")
        String nextMaintenanceDate) {
}
