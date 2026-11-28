package pe.com.agridron.inventory.domain.model.commands;

import java.time.LocalDate;

/**
 * Command to update an agrochemical product.
 *
 * @param agrochemicalId             product to update
 * @param name                       commercial name
 * @param type                       product type (herbicide, fungicide, etc.)
 * @param activeIngredient           active ingredient
 * @param recommendedDoseLitersPerHa recommended dose in liters per hectare
 * @param stockLiters                available stock in liters
 * @param minimumStockLiters         minimum stock before the low stock warning
 * @param expirationDate             expiration date
 */
public record UpdateAgrochemicalCommand(
        Long agrochemicalId,
        String name,
        String type,
        String activeIngredient,
        Double recommendedDoseLitersPerHa,
        Double stockLiters,
        Double minimumStockLiters,
        LocalDate expirationDate) {

    public UpdateAgrochemicalCommand {
        if (agrochemicalId == null || agrochemicalId <= 0) {
            throw new IllegalArgumentException("agrochemicalId must be positive");
        }
    }
}
