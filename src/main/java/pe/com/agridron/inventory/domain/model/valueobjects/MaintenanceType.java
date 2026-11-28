package pe.com.agridron.inventory.domain.model.valueobjects;

/**
 * Maintenance type of a drone (DR-005).
 *
 * <p>Only the preventive one updates the service dates and resets the flight hours. The
 * corrective one is added to the history without changing the drone.</p>
 */
public enum MaintenanceType {
    PREVENTIVE,
    CORRECTIVE
}
