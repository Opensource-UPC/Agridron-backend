package pe.com.agridron.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Output JSON of an agrochemical product, with the low stock and expired warnings (DR-003).
 */
@Schema(name = "AgrochemicalResponse", description = "Agrochemical information")
public record AgrochemicalResource(
        @Schema(description = "Agrochemical identifier", example = "1")
        Long id,

        @Schema(description = "Commercial name", example = "Glifosato 480")
        String name,

        @Schema(description = "Product type", example = "Herbicida")
        String type,

        @Schema(description = "Active ingredient", example = "Glifosato")
        String activeIngredient,

        @Schema(description = "Recommended dose in liters per hectare", example = "2.5")
        Double recommendedDoseLitersPerHa,

        @Schema(description = "Available stock in liters", example = "120")
        Double stockLiters,

        @Schema(description = "Minimum stock before the low stock warning", example = "20")
        Double minimumStockLiters,

        @Schema(description = "Expiration date (yyyy-MM-dd)", example = "2027-06-30")
        String expirationDate,

        @Schema(description = "True when the stock is at or below the minimum", example = "false")
        boolean lowStock,

        @Schema(description = "True when the product is already expired", example = "false")
        boolean expired) {
}
