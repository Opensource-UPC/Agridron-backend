package pe.com.agridron.flight.application.commandservices;

import pe.com.agridron.flight.domain.model.aggregates.Mission;
import pe.com.agridron.flight.domain.model.commands.CancelMissionCommand;
import pe.com.agridron.flight.domain.model.commands.CompleteMissionCommand;
import pe.com.agridron.flight.domain.model.commands.CreateMissionCommand;
import pe.com.agridron.flight.domain.model.commands.ReportMissionIncidentCommand;
import pe.com.agridron.flight.domain.model.commands.StartMissionCommand;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Application service that handles mission write commands.
 */
public interface MissionCommandService {

    /**
     * Schedules a new mission.
     *
     * @param command the creation command
     * @return the created mission or a validation/not-found error
     */
    Result<Mission, ApplicationError> handle(CreateMissionCommand command);

    /**
     * Starts a scheduled mission.
     *
     * @param command the start command
     * @return the updated mission or a not-found/invalid-state error
     */
    Result<Mission, ApplicationError> handle(StartMissionCommand command);

    /**
     * Completes an in-progress mission.
     *
     * @param command the completion command
     * @return the updated mission or a not-found/invalid-state error
     */
    Result<Mission, ApplicationError> handle(CompleteMissionCommand command);

    /**
     * Cancels a scheduled or in-progress mission.
     *
     * @param command the cancellation command
     * @return the updated mission or a not-found/invalid-state error
     */
    Result<Mission, ApplicationError> handle(CancelMissionCommand command);

    /**
     * Reports an incident on an in-progress mission.
     *
     * @param command the incident report command
     * @return the updated mission or a not-found/invalid-state error
     */
    Result<Mission, ApplicationError> handle(ReportMissionIncidentCommand command);
}
