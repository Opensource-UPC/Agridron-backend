package pe.com.agridron.inventory.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Input JSON to update a nozzle and its warehouse stock.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "UpdateNozzleRequest", description = "Nozzle data and warehouse stock")
public record UpdateNozzleResource(
        @Schema(description = "Nozzle type", example = "Abanico plano")
        @NotBlank(message = "is required")
        @Size(max = 60, message = "must have at most 60 characters")
        String type,

        @Schema(description = "Diameter in millimeters", example = "7")
        @NotNull(message = "is required")
        @Positive(message = "must be a positive number")
        Double diameterMm,

        @Schema(description = "Units in good state", example = "10")
        @NotNull(message = "is required")
        @PositiveOrZero(message = "must not be negative")
        Integer goodUnits,

        @Schema(description = "Worn units", example = "2")
        @NotNull(message = "is required")
        @PositiveOrZero(message = "must not be negative")
        Integer wornUnits,

        @Schema(description = "Damaged units", example = "0")
        @NotNull(message = "is required")
        @PositiveOrZero(message = "must not be negative")
        Integer damagedUnits) {
}
