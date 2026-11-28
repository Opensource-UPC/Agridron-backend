package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.commands.UpdateAgrochemicalCommand;
import pe.com.agridron.inventory.interfaces.rest.resources.UpdateAgrochemicalResource;

/**
 * Converts the input JSON into a {@link UpdateAgrochemicalCommand}.
 */
public final class UpdateAgrochemicalCommandFromResourceAssembler {

    private UpdateAgrochemicalCommandFromResourceAssembler() {
    }

    public static UpdateAgrochemicalCommand toCommandFromResource(Long agrochemicalId,
                                                                  UpdateAgrochemicalResource resource) {
        return new UpdateAgrochemicalCommand(
                agrochemicalId,
                resource.name(),
                resource.type(),
                resource.activeIngredient(),
                resource.recommendedDoseLitersPerHa(),
                resource.stockLiters(),
                resource.minimumStockLiters(),
                DateResourceAssembler.toRequiredDate(resource.expirationDate(), "expirationDate"));
    }
}
