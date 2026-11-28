package pe.com.agridron.inventory.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Input JSON to update a drone ("Edit drone" form).
 *
 * <p>It ignores the fields that are not updated here even if the frontend sends them
 * ({@code id}, {@code serialNumber}, {@code nozzleId}, {@code flightHours}).</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "UpdateDroneRequest", description = "Editable data of a drone")
public record UpdateDroneResource(
        @Schema(description = "Drone model", example = "RTX-6030")
        @NotBlank(message = "is required")
        @Size(max = 80, message = "must have at most 80 characters")
        String model,

        @Schema(description = "Battery level (0-100)", example = "80")
        @NotNull(message = "is required")
        @Min(value = 0, message = "must be between 0 and 100")
        @Max(value = 100, message = "must be between 0 and 100")
        Integer batteryLevel,

        @Schema(description = "Operational status",
                allowableValues = {"available", "in-flight", "maintenance", "out-of-service"},
                example = "available")
        @NotBlank(message = "is required")
        String status,

        @Schema(description = "Tank capacity in liters", example = "35")
        @NotNull(message = "is required")
        @Positive(message = "must be a positive number")
        Double tankCapacityLiters,

        @Schema(description = "Last maintenance date (yyyy-MM-dd), optional", example = "2026-11-04")
        String lastMaintenanceDate,

        @Schema(description = "Next maintenance date (yyyy-MM-dd), optional", example = "2027-01-05")
        String nextMaintenanceDate,

        @Schema(description = "Image URL, optional")
        @Size(max = 500, message = "must have at most 500 characters")
        String urlimg) {
}
