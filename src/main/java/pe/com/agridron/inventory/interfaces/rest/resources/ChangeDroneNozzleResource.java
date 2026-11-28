package pe.com.agridron.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Input JSON to change the nozzle of a drone (DR-004).
 */
@Schema(name = "ChangeDroneNozzleRequest", description = "New nozzle and state of the retired one")
public record ChangeDroneNozzleResource(
        @Schema(description = "Nozzle to install", example = "2")
        @NotNull(message = "is required")
        @Positive(message = "must be a positive number")
        Long nozzleId,

        @Schema(description = "State in which the retired nozzle returns to the warehouse",
                allowableValues = {"good", "worn", "damaged"},
                example = "worn")
        @NotBlank(message = "is required")
        String retiredState) {
}
