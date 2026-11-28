package pe.com.agridron.inventory.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Input JSON to register an agrochemical product (DR-003).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "CreateAgrochemicalRequest", description = "Data required to register an agrochemical")
public record CreateAgrochemicalResource(
        @Schema(description = "Commercial name", example = "Glifosato 480")
        @NotBlank(message = "is required")
        @Size(max = 120, message = "must have at most 120 characters")
        String name,

        @Schema(description = "Product type", example = "Herbicida")
        @NotBlank(message = "is required")
        @Size(max = 60, message = "must have at most 60 characters")
        String type,

        @Schema(description = "Active ingredient", example = "Glifosato")
        @NotBlank(message = "is required")
        @Size(max = 120, message = "must have at most 120 characters")
        String activeIngredient,

        @Schema(description = "Recommended dose in liters per hectare", example = "2.5")
        @NotNull(message = "is required")
        @Positive(message = "must be a positive number")
        Double recommendedDoseLitersPerHa,

        @Schema(description = "Available stock in liters", example = "120")
        @NotNull(message = "is required")
        @PositiveOrZero(message = "must not be negative")
        Double stockLiters,

        @Schema(description = "Minimum stock before the low stock warning", example = "20")
        @NotNull(message = "is required")
        @PositiveOrZero(message = "must not be negative")
        Double minimumStockLiters,

        @Schema(description = "Expiration date (yyyy-MM-dd), not in the past", example = "2027-06-30")
        @NotBlank(message = "is required")
        String expirationDate) {
}
