package pe.com.agridron.inventory.interfaces.rest.transform;

import pe.com.agridron.inventory.application.internal.time.BusinessDate;
import pe.com.agridron.inventory.domain.model.aggregates.Agrochemical;
import pe.com.agridron.inventory.interfaces.rest.resources.AgrochemicalResource;

/**
 * Converts the {@link Agrochemical} aggregate into the output JSON, with its warnings.
 */
public final class AgrochemicalResourceFromEntityAssembler {

    private AgrochemicalResourceFromEntityAssembler() {
    }

    public static AgrochemicalResource toResourceFromEntity(Agrochemical agrochemical) {
        return new AgrochemicalResource(
                agrochemical.getId(),
                agrochemical.getName(),
                agrochemical.getType(),
                agrochemical.getActiveIngredient(),
                agrochemical.getRecommendedDoseLitersPerHa(),
                agrochemical.getStockLiters(),
                agrochemical.getMinimumStockLiters(),
                DateResourceAssembler.toIsoDate(agrochemical.getExpirationDate()),
                agrochemical.isLowStock(),
                agrochemical.isExpiredOn(BusinessDate.today()));
    }
}
