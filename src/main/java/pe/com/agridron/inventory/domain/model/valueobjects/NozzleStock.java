package pe.com.agridron.inventory.domain.model.valueobjects;

/**
 * Warehouse stock of a nozzle type, split by the state of the units.
 *
 * <p>It is immutable: every operation returns a new {@code NozzleStock}. No counter can be
 * negative. Good or worn units can be installed (good ones first). Damaged units are never
 * installed.</p>
 *
 * @param goodUnits    units in good state
 * @param wornUnits    worn units
 * @param damagedUnits damaged units
 */
public record NozzleStock(int goodUnits, int wornUnits, int damagedUnits) {

    public NozzleStock {
        if (goodUnits < 0 || wornUnits < 0 || damagedUnits < 0) {
            throw new IllegalArgumentException("Nozzle stock units must not be negative");
        }
    }

    /**
     * Empty stock (0 units in every state).
     */
    public static NozzleStock empty() {
        return new NozzleStock(0, 0, 0);
    }

    /**
     * Total units in the warehouse, regardless of their state.
     */
    public int total() {
        return goodUnits + wornUnits + damagedUnits;
    }

    /**
     * Units that can be installed in a drone (good + worn).
     */
    public int installableUnits() {
        return goodUnits + wornUnits;
    }

    /**
     * Indicates whether there is at least one unit that can be installed.
     */
    public boolean hasInstallableUnits() {
        return installableUnits() > 0;
    }

    /**
     * Agrega unidades nuevas (en buen estado).
     */
    public NozzleStock restock(int units) {
        requirePositive(units);
        return new NozzleStock(goodUnits + units, wornUnits, damagedUnits);
    }

    /**
     * Pasa unidades buenas a desgastadas.
     */
    public NozzleStock markAsWorn(int units) {
        requirePositive(units);
        requireEnoughGoodUnits(units);
        return new NozzleStock(goodUnits - units, wornUnits + units, damagedUnits);
    }

    /**
     * Moves good units to damaged.
     */
    public NozzleStock markAsDamaged(int units) {
        requirePositive(units);
        requireEnoughGoodUnits(units);
        return new NozzleStock(goodUnits - units, wornUnits, damagedUnits + units);
    }

    /**
     * Takes one unit from the warehouse to install it in a drone: a good one if there is any,
     * otherwise a worn one.
     */
    public NozzleStock takeOne() {
        if (goodUnits > 0) {
            return new NozzleStock(goodUnits - 1, wornUnits, damagedUnits);
        }
        if (wornUnits > 0) {
            return new NozzleStock(goodUnits, wornUnits - 1, damagedUnits);
        }
        throw new IllegalStateException("Nozzle has no installable units");
    }

    /**
     * Adds one unit returned to the warehouse in the given state.
     *
     * @throws IllegalArgumentException if the state is {@code null}
     */
    public NozzleStock returnOne(NozzleUnitState state) {
        if (state == null) {
            throw new IllegalArgumentException("state is required");
        }
        if (state == NozzleUnitState.GOOD) {
            return new NozzleStock(goodUnits + 1, wornUnits, damagedUnits);
        }
        if (state == NozzleUnitState.WORN) {
            return new NozzleStock(goodUnits, wornUnits + 1, damagedUnits);
        }
        return new NozzleStock(goodUnits, wornUnits, damagedUnits + 1);
    }

    private static void requirePositive(int units) {
        if (units <= 0) {
            throw new IllegalArgumentException("units must be positive");
        }
    }

    private void requireEnoughGoodUnits(int units) {
        if (units > goodUnits) {
            throw new IllegalStateException(
                    "Not enough good units: requested %d, available %d".formatted(units, goodUnits));
        }
    }
}