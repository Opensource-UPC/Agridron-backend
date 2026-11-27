package pe.com.agridron.flight.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * Request payload for creating (scheduling) a mission.
 */
@Schema(description = "Payload to schedule a new flight mission")
public record CreateMissionResource(

        @NotNull(message = "parcelId is required")
        @Positive(message = "parcelId must be a positive number")
        @Schema(description = "Parcel to be sprayed", example = "1")
        Long parcelId,

        @NotNull(message = "droneId is required")
        @Positive(message = "droneId must be a positive number")
        @Schema(description = "Drone assigned to the mission", example = "1")
        Long droneId,

        @NotNull(message = "nozzleId is required")
        @Positive(message = "nozzleId must be a positive number")
        @Schema(description = "Nozzle attached to the drone", example = "1")
        Long nozzleId,

        @NotBlank(message = "title is required")
        @Size(max = 200, message = "title must not exceed 200 characters")
        @Schema(description = "Short descriptive title", example = "Morning spray – Plot A")
        String title,

        @Size(max = 2000, message = "description must not exceed 2000 characters")
        @Schema(description = "Optional mission details", example = "Fungicide application cycle 3")
        String description,

        @NotNull(message = "scheduledAt is required")
        @Schema(description = "Planned start time (ISO 8601 UTC)", example = "2026-12-01T08:00:00Z")
        Instant scheduledAt) {
}
