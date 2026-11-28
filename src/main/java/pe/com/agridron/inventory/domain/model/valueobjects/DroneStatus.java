package pe.com.agridron.inventory.domain.model.valueobjects;


/**
 * Operational status of a drone.
 *
 * <p>The API exposes them in lowercase with hyphens ({@code available}, {@code in-flight},
 * {@code maintenance}, {@code out-of-service}), as the frontend uses them. That conversion
 * is done in the interfaces layer, not here.</p>
 */
public enum DroneStatus {
    AVAILABLE,
    IN_FLIGHT,
    MAINTENANCE,
    OUT_OF_SERVICE
}