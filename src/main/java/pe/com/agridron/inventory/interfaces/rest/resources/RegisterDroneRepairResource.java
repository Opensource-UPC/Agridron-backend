package pe.com.agridron.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Input JSON to register the repair of an incident (DR-006).
 */
@Schema(name = "RegisterDroneRepairRequest", description = "Data of the repair of an incident")
public record RegisterDroneRepairResource(
        @Schema(description = "Repair date (yyyy-MM-dd), not in the future", example = "2026-11-28")
        @NotBlank(message = "is required")
        String date,

        @Schema(description = "What was repaired", example = "Reemplazo del motor 3")
        @NotBlank(message = "is required")
        @Size(max = 500, message = "must have at most 500 characters")
        String description,

        @Schema(description = "Responsible technician", example = "Carlos Rojas")
        @NotBlank(message = "is required")
        @Size(max = 120, message = "must have at most 120 characters")
        String technician) {
}
