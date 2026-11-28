package pe.com.agridron.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Input JSON to change only the status of a drone.
 */
@Schema(name = "ChangeDroneStatusRequest", description = "New operational status of a drone")
public record ChangeDroneStatusResource(
        @Schema(description = "Operational status",
                allowableValues = {"available", "in-flight", "maintenance", "out-of-service"},
                example = "maintenance")
        @NotBlank(message = "is required")
        String status) {
}
