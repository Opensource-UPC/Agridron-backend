package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.domain.model.commands.CreateAgrochemicalCommand;
import pe.com.agridron.inventory.interfaces.rest.resources.CreateAgrochemicalResource;

/**
 * Converts the input JSON into a {@link CreateAgrochemicalCommand}.
 */
public final class CreateAgrochemicalCommandFromResourceAssembler {

    private CreateAgrochemicalCommandFromResourceAssembler() {
    }

    public static CreateAgrochemicalCommand toCommandFromResource(CreateAgrochemicalResource resource) {
        return new CreateAgrochemicalCommand(
                resource.name(),
                resource.type(),
                resource.activeIngredient(),
                resource.recommendedDoseLitersPerHa(),
                resource.stockLiters(),
                resource.minimumStockLiters(),
                DateResourceAssembler.toRequiredDate(resource.expirationDate(), "expirationDate"));
    }
}
