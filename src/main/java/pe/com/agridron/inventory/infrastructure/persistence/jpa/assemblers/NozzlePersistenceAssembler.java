package pe.com.agridron.inventory.infrastructure.persistence.jpa.assemblers;


import pe.com.agridron.inventory.domain.model.aggregates.Nozzle;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleStock;
import pe.com.agridron.inventory.infrastructure.persistence.jpa.entities.NozzlePersistenceEntity;

/**
 * Converts between the {@link Nozzle} aggregate and its JPA row.
 */
public final class NozzlePersistenceAssembler {

    private NozzlePersistenceAssembler() {
    }

    public static Nozzle toDomainFromPersistence(NozzlePersistenceEntity entity) {
        if (entity == null) {
            return null;
        }
        return Nozzle.reconstitute(
                entity.getId(),
                entity.getType(),
                entity.getDiameterMm(),
                new NozzleStock(entity.getGoodUnits(), entity.getWornUnits(), entity.getDamagedUnits()));
    }

    public static NozzlePersistenceEntity toPersistenceFromDomain(Nozzle nozzle) {
        if (nozzle == null) {
            return null;
        }
        var stock = nozzle.getStock();
        var entity = new NozzlePersistenceEntity(
                nozzle.getType(),
                nozzle.getDiameterMm(),
                stock.goodUnits(),
                stock.wornUnits(),
                stock.damagedUnits());
        entity.setId(nozzle.getId());
        return entity;
    }

    /**
     * Copies what can change (type, diameter and stock) into a row that already exists.
     */
    public static void copyToPersistence(Nozzle nozzle, NozzlePersistenceEntity entity) {
        var stock = nozzle.getStock();
        entity.updateDetails(nozzle.getType(), nozzle.getDiameterMm());
        entity.updateStock(stock.goodUnits(), stock.wornUnits(), stock.damagedUnits());
    }
}