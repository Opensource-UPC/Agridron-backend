package pe.com.agridron.flight.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.agridron.flight.domain.model.valueobjects.MissionStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Response representation of a mission.
 */
@Schema(description = "Mission details")
public record MissionResource(

        @Schema(description = "Mission identifier", example = "1")
        Long id,

        @Schema(description = "Parcel identifier", example = "1")
        Long parcelId,

        @Schema(description = "Drone identifier", example = "1")
        Long droneId,

        @Schema(description = "Nozzle identifier", example = "1")
        Long nozzleId,

        @Schema(description = "Short title", example = "Morning spray – Plot A")
        String title,

        @Schema(description = "Optional description", example = "Fungicide application cycle 3")
        String description,

        @Schema(description = "Planned start time (UTC)", example = "2026-12-01T08:00:00Z")
        Instant scheduledAt,

        @Schema(description = "Actual start time (UTC); null if not yet started")
        Instant startedAt,

        @Schema(description = "Completion time (UTC); null if not yet completed")
        Instant completedAt,

        @Schema(description = "Area sprayed in hectares; null if mission not yet completed", example = "2.35")
        BigDecimal areaSprayedHectares,

        @Schema(description = "Incident description; null if no incident was reported")
        String incidentDescription,

        @Schema(description = "Current mission status", example = "SCHEDULED")
        MissionStatus status) {
}
