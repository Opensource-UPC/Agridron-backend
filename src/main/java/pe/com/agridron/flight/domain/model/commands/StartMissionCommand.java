package pe.com.agridron.flight.domain.model.commands;

/**
 * Starts a scheduled mission.
 *
 * @param missionId the mission to start
 */
public record StartMissionCommand(Long missionId) {
}
