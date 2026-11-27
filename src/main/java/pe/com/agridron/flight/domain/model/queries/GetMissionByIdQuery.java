package pe.com.agridron.flight.domain.model.queries;

/**
 * Fetches a single mission by its identifier.
 *
 * @param missionId the identifier of the mission to retrieve
 */
public record GetMissionByIdQuery(Long missionId) {
}
