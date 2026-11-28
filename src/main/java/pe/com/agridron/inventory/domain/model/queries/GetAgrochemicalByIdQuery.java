package pe.com.agridron.inventory.domain.model.queries;

/**
 * Query to get an agrochemical product by its id.
 *
 * @param agrochemicalId identifier, always positive
 */
public record GetAgrochemicalByIdQuery(Long agrochemicalId) {

    public GetAgrochemicalByIdQuery {
        if (agrochemicalId == null || agrochemicalId <= 0) {
            throw new IllegalArgumentException("agrochemicalId must be positive");
        }
    }
}
