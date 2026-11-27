package pe.com.agridron.flight.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request payload for completing a mission.
 */
@Schema(description = "Payload to mark a mission as completed")
public record CompleteMissionResource(

        @NotNull(message = "areaSprayedHectares is required")
        @DecimalMin(value = "0.0001", message = "areaSprayedHectares must be greater than zero")
        @Schema(description = "Actual area sprayed in hectares", example = "2.35")
        BigDecimal areaSprayedHectares) {
}
