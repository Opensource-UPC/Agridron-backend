package pe.com.agridron.flight.domain.model.commands;

/**
 * Cancels a scheduled or in-progress mission.
 *
 * @param missionId the mission to cancel
 */
public record CancelMissionCommand(Long missionId) {
}
