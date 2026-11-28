package pe.com.agridron.inventory.infrastructure.persistence.jpa.assemblers;

import pe.com.agridron.inventory.domain.model.aggregates.Agrochemical;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.entities.AgrochemicalPersistenceEntity;

/**
 * Converts between the {@link Agrochemical} aggregate and its JPA row.
 */
public final class AgrochemicalPersistenceAssembler {

    private AgrochemicalPersistenceAssembler() {
    }

    public static Agrochemical toDomainFromPersistence(AgrochemicalPersistenceEntity entity) {
        if (entity == null) {
            return null;
        }
        return Agrochemical.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getType(),
                entity.getActiveIngredient(),
                entity.getRecommendedDoseLitersPerHa(),
                entity.getStockLiters(),
                entity.getMinimumStockLiters(),
                entity.getExpirationDate());
    }

    public static AgrochemicalPersistenceEntity toPersistenceFromDomain(Agrochemical agrochemical) {
        if (agrochemical == null) {
            return null;
        }
        var entity = new AgrochemicalPersistenceEntity(
                agrochemical.getName(),
                agrochemical.getType(),
                agrochemical.getActiveIngredient(),
                agrochemical.getRecommendedDoseLitersPerHa(),
                agrochemical.getStockLiters(),
                agrochemical.getMinimumStockLiters(),
                agrochemical.getExpirationDate());
        entity.setId(agrochemical.getId());
        return entity;
    }

    /**
     * Copies the state of the aggregate into a row that already exists.
     */
    public static void copyToPersistence(Agrochemical agrochemical, AgrochemicalPersistenceEntity entity) {
        entity.update(
                agrochemical.getName(),
                agrochemical.getType(),
                agrochemical.getActiveIngredient(),
                agrochemical.getRecommendedDoseLitersPerHa(),
                agrochemical.getStockLiters(),
                agrochemical.getMinimumStockLiters(),
                agrochemical.getExpirationDate());
    }
}
