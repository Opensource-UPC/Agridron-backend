package pe.com.agridron.inventory.domain.model.valueobjects;

/**
 * State in which a nozzle removed from a drone returns to the warehouse (DR-004).
 */
public enum NozzleUnitState {
    GOOD,
    WORN,
    DAMAGED
}
