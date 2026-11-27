package pe.com.agridron.flight.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for reporting an incident on a mission.
 */
@Schema(description = "Payload to report an incident on an in-progress mission")
public record ReportMissionIncidentResource(

        @NotBlank(message = "description is required")
        @Size(max = 2000, message = "description must not exceed 2000 characters")
        @Schema(description = "Description of the incident", example = "Nozzle clog detected at 40% completion")
        String description) {
}
