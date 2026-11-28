package pe.com.agridron.inventory.domain.model.queries;

/**
 * Query to get a drone by its id.
 *
 * @param droneId identifier, always positive
 */
public record GetDroneByIdQuery(Long droneId) {

    public GetDroneByIdQuery {
        if (droneId == null || droneId <= 0) {
            throw new IllegalArgumentException("droneId must be positive");
        }
    }
}