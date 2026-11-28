package pe.com.agridron.flight.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.agridron.flight.application.commandservices.MissionCommandService;
import pe.com.agridron.flight.domain.model.aggregates.Mission;
import pe.com.agridron.flight.domain.model.commands.CancelMissionCommand;
import pe.com.agridron.flight.domain.model.commands.CompleteMissionCommand;
import pe.com.agridron.flight.domain.model.commands.CreateMissionCommand;
import pe.com.agridron.flight.domain.model.commands.ReportMissionIncidentCommand;
import pe.com.agridron.flight.domain.model.commands.StartMissionCommand;
import pe.com.agridron.flight.domain.repositories.MissionRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Transactional implementation of the mission command service.
 */
@Service
@Transactional
public class MissionCommandServiceImpl implements MissionCommandService {

    private final MissionRepository missionRepository;

    public MissionCommandServiceImpl(MissionRepository missionRepository) {
        this.missionRepository = missionRepository;
    }

    @Override
    public Result<Mission, ApplicationError> handle(CreateMissionCommand command) {
        // Business rule: a parcel cannot have more than one active (scheduled or in-progress) mission at a time.
        if (missionRepository.existsActiveMissionForParcel(command.parcelId())) {
            return Result.failure(ApplicationError.conflict(
                    "Mission",
                    "Parcel %d already has an active mission".formatted(command.parcelId())));
        }

        // Business rule: a drone cannot be assigned to two active missions.
        if (missionRepository.existsActiveMissionForDrone(command.droneId())) {
            return Result.failure(ApplicationError.conflict(
                    "Mission",
                    "Drone %d is already assigned to an active mission".formatted(command.droneId())));
        }

        Mission mission;
        try {
            mission = Mission.schedule(
                    command.parcelId(),
                    command.droneId(),
                    command.nozzleId(),
                    command.title(),
                    command.description(),
                    command.scheduledAt());
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("mission", e.getMessage()));
        }

        return Result.success(missionRepository.save(mission));
    }

    @Override
    public Result<Mission, ApplicationError> handle(StartMissionCommand command) {
        var mission = missionRepository.findById(command.missionId()).orElse(null);
        if (mission == null) {
            return Result.failure(notFound(command.missionId()));
        }
        try {
            mission.start();
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.invalidState("Mission", e.getMessage()));
        }
        return Result.success(missionRepository.save(mission));
    }

    @Override
    public Result<Mission, ApplicationError> handle(CompleteMissionCommand command) {
        var mission = missionRepository.findById(command.missionId()).orElse(null);
        if (mission == null) {
            return Result.failure(notFound(command.missionId()));
        }
        try {
            mission.complete(command.areaSprayedHectares());
        } catch (IllegalStateException | IllegalArgumentException e) {
            return Result.failure(ApplicationError.invalidState("Mission", e.getMessage()));
        }
        return Result.success(missionRepository.save(mission));
    }

    @Override
    public Result<Mission, ApplicationError> handle(CancelMissionCommand command) {
        var mission = missionRepository.findById(command.missionId()).orElse(null);
        if (mission == null) {
            return Result.failure(notFound(command.missionId()));
        }
        try {
            mission.cancel();
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.invalidState("Mission", e.getMessage()));
        }
        return Result.success(missionRepository.save(mission));
    }

    @Override
    public Result<Mission, ApplicationError> handle(ReportMissionIncidentCommand command) {
        var mission = missionRepository.findById(command.missionId()).orElse(null);
        if (mission == null) {
            return Result.failure(notFound(command.missionId()));
        }
        try {
            mission.reportIncident(command.description());
        } catch (IllegalStateException | IllegalArgumentException e) {
            return Result.failure(ApplicationError.invalidState("Mission", e.getMessage()));
        }
        return Result.success(missionRepository.save(mission));
    }

    private ApplicationError notFound(Long id) {
        return ApplicationError.notFound("Mission", String.valueOf(id));
    }
}
