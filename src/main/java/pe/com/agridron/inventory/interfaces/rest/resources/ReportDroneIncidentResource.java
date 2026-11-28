package pe.com.agridron.inventory.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Input JSON to report a failure on a drone (DR-006).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "ReportDroneIncidentRequest", description = "Data required to report a drone failure")
public record ReportDroneIncidentResource(
        @Schema(description = "Drone with the failure", example = "1")
        @NotNull(message = "is required")
        @Positive(message = "must be a positive number")
        Long droneId,

        @Schema(description = "Failure description", example = "El motor 3 no responde")
        @NotBlank(message = "is required")
        @Size(max = 500, message = "must have at most 500 characters")
        String description) {
}
