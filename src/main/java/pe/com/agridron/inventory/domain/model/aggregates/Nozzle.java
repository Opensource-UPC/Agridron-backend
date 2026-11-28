
package pe.com.agridron.inventory.domain.model.aggregates;

import lombok.Getter;
import pe.com.agridron.inventory.domain.model.services.DomainValidation;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleStock;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleUnitState;
import pe.com.agridron.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

/**
 * Nozzle type of the inventory catalog, with its warehouse stock.
 *
 * <p>Domain aggregate without JPA annotations (see ADR-003). Business rules are checked in
 * the command service before calling these methods. The validations here are the last
 * barrier to avoid leaving the aggregate in an invalid state.</p>
 */
@Getter
public class Nozzle extends AbstractDomainAggregateRoot<Nozzle> {

    private static final int TYPE_MAX_LENGTH = 60;

    private Long id;
    private String type;
    private Double diameterMm;
    private NozzleStock stock;

    private Nozzle(String type, Double diameterMm, NozzleStock stock) {
        this.type = DomainValidation.requireText(type, "type", TYPE_MAX_LENGTH);
        this.diameterMm = DomainValidation.requirePositive(diameterMm, "diameterMm");
        this.stock = stock != null ? stock : NozzleStock.empty();
    }

    /**
     * Registers a new nozzle type in the catalog.
     */
    public static Nozzle register(String type, Double diameterMm, NozzleStock initialStock) {
        return new Nozzle(type, diameterMm, initialStock);
    }

    /**
     * Rebuilds an existing nozzle from what is saved in the database.
     */
    public static Nozzle reconstitute(Long id, String type, Double diameterMm, NozzleStock stock) {
        var nozzle = new Nozzle(type, diameterMm, stock);
        nozzle.id = DomainValidation.requirePositive(id, "id");
        return nozzle;
    }

    /** Agrega unidades nuevas en buen estado. */
    public void restock(int units) {
        this.stock = stock.restock(units);
    }

    /** Pasa unidades buenas a desgastadas. */
    public void markAsWorn(int units) {
        this.stock = stock.markAsWorn(units);
    }

    /** Moves good units to damaged. */
    public void markAsDamaged(int units) {
        this.stock = stock.markAsDamaged(units);
    }

    /** Indicates whether there is at least one unit (good or worn) to install in a drone. */
    public boolean hasInstallableUnits() {
        return stock.hasInstallableUnits();
    }

    /** Takes one unit to install it in a drone (good first, then worn). */
    public void takeOneUnit() {
        this.stock = stock.takeOne();
    }

    /**
     * Returns to the warehouse a unit removed from a drone, in the given state (DR-004).
     */
    public void returnUnit(NozzleUnitState state) {
        this.stock = stock.returnOne(state);
    }

    /**
     * Replaces the type, the diameter and the stock of the nozzle (DR-004).
     *
     * @throws IllegalArgumentException if some data is invalid
     */
    public void updateDetails(String type, Double diameterMm, NozzleStock newStock) {
        var validatedType = DomainValidation.requireText(type, "type", TYPE_MAX_LENGTH);
        var validatedDiameter = DomainValidation.requirePositive(diameterMm, "diameterMm");
        if (newStock == null) {
            throw new IllegalArgumentException("stock is required");
        }

        this.type = validatedType;
        this.diameterMm = validatedDiameter;
        this.stock = newStock;
    }
}