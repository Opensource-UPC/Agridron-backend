package pe.com.agridron.inventory.domain.model.queries;

/**
 * Query to get a drone incident by its id.
 *
 * @param droneIncidentId identifier, always positive
 */
public record GetDroneIncidentByIdQuery(Long droneIncidentId) {

    public GetDroneIncidentByIdQuery {
        if (droneIncidentId == null || droneIncidentId <= 0) {
            throw new IllegalArgumentException("droneIncidentId must be positive");
        }
    }
}
