package pe.com.agridron.flight.domain.model.valueobjects;

/**
 * Lifecycle status of a flight mission.
 *
 * <p>Allowed transitions:
 * <pre>
 *   SCHEDULED → IN_PROGRESS → COMPLETED
 *                            → CANCELLED
 *             → CANCELLED
 * </pre>
 * Any other transition is rejected by the aggregate.</p>
 */
public enum MissionStatus {
    /** Mission has been created and is waiting to start. */
    SCHEDULED,
    /** Mission is currently being executed. */
    IN_PROGRESS,
    /** Mission finished successfully. */
    COMPLETED,
    /** Mission was cancelled before or during execution. */
    CANCELLED
}
