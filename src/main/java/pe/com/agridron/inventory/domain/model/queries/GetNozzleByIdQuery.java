package pe.com.agridron.inventory.domain.model.queries;


/**
 * Query to get a nozzle by its id.
 *
 * @param nozzleId identifier, always positive
 */
public record GetNozzleByIdQuery(Long nozzleId) {

    public GetNozzleByIdQuery {
        if (nozzleId == null || nozzleId <= 0) {
            throw new IllegalArgumentException("nozzleId must be positive");
        }
    }
}