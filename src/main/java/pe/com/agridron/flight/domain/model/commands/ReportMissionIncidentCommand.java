package pe.com.agridron.flight.domain.model.commands;

/**
 * Reports an incident on an in-progress mission.
 *
 * @param missionId   the mission on which the incident occurred
 * @param description a description of the incident
 */
public record ReportMissionIncidentCommand(Long missionId, String description) {
}
