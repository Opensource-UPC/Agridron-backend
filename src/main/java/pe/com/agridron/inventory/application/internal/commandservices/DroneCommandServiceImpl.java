package pe.com.agridron.inventory.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.agridron.inventory.application.commandservices.DroneCommandService;
import pe.com.agridron.inventory.domain.model.aggregates.Drone;
import pe.com.agridron.inventory.domain.model.aggregates.Nozzle;
import pe.com.agridron.inventory.domain.model.commands.ChangeDroneNozzleCommand;
import pe.com.agridron.inventory.domain.model.commands.ChangeDroneStatusCommand;
import pe.com.agridron.inventory.domain.model.commands.CreateDroneCommand;
import pe.com.agridron.inventory.domain.model.commands.DeleteDroneCommand;
import pe.com.agridron.inventory.domain.model.commands.UpdateDroneCommand;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleId;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleUnitState;
import pe.com.agridron.inventory.domain.repositories.DroneRepository;
import pe.com.agridron.inventory.domain.repositories.NozzleRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Implementation of the use cases that modify drones.
 *
 * <p>Business rules that involve more than one aggregate or the repository are checked
 * here before touching the domain. If a rule fails, {@code Result.failure(...)} is
 * returned and nothing is saved.</p>
 */
@Service
public class DroneCommandServiceImpl implements DroneCommandService {

    private static final String DRONE = "Drone";
    private static final String NOZZLE = "Nozzle";
    private static final String INSUFFICIENT_STOCK = "INSUFFICIENT_STOCK";


    private final DroneRepository droneRepository;
    private final NozzleRepository nozzleRepository;

    public DroneCommandServiceImpl(DroneRepository droneRepository, NozzleRepository nozzleRepository) {
        this.droneRepository = droneRepository;
        this.nozzleRepository = nozzleRepository;
    }



    /**
     * Registers a drone (DR-001) and installs its initial nozzle.
     *
     * <ol>
     *   <li>The drone data must be valid (400 VALIDATION_ERROR).</li>
     *   <li>The serial number must not be repeated (409 DRONE_CONFLICT).</li>
     *   <li>The nozzle must exist (404 NOZZLE_NOT_FOUND).</li>
     *   <li>The nozzle must have a good or worn unit (422 INSUFFICIENT_STOCK).</li>
     *   <li>The unit is taken and the drone is saved in the same transaction.</li>
     * </ol>
     */
    @Override
    @Transactional
    public Result<Drone, ApplicationError> handle(CreateDroneCommand command) {
        Drone drone;
        try {
            drone = Drone.register(
                    command.serialNumber(),
                    command.model(),
                    command.batteryLevel(),
                    new NozzleId(command.nozzleId()),
                    command.tankCapacityLiters(),
                    command.lastMaintenanceDate(),
                    command.nextMaintenanceDate(),
                    command.urlimg());
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("drone", ex.getMessage()));
        }

        if (droneRepository.existsBySerialNumber(drone.getSerialNumber())) {
            return Result.failure(ApplicationError.conflict(
                    DRONE,
                    "A drone with serial number '%s' already exists".formatted(drone.getSerialNumber())));
        }

        var nozzle = nozzleRepository.findById(command.nozzleId()).orElse(null);
        if (nozzle == null) {
            return Result.failure(ApplicationError.notFound(NOZZLE, String.valueOf(command.nozzleId())));
        }

        if (!nozzle.hasInstallableUnits()) {
            return Result.failure(new ApplicationError(
                    INSUFFICIENT_STOCK,
                    "Insufficient stock for %s".formatted(NOZZLE),
                    "Nozzle %d has no good or worn units to install".formatted(nozzle.getId())));
        }

        nozzle.takeOneUnit();
        nozzleRepository.save(nozzle);
        return Result.success(droneRepository.save(drone));
    }

    /**
     * Updates the data of a drone. Invalid data -> 400 VALIDATION_ERROR.
     */
    @Override
    @Transactional
    public Result<Drone, ApplicationError> handle(UpdateDroneCommand command) {
        var drone = droneRepository.findById(command.droneId());
        if (drone.isEmpty()) {
            return Result.failure(droneNotFound(command.droneId()));
        }

        try {
            drone.get().updateDetails(
                    command.model(),
                    command.batteryLevel(),
                    command.status(),
                    command.tankCapacityLiters(),
                    command.lastMaintenanceDate(),
                    command.nextMaintenanceDate(),
                    command.urlimg());
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("drone", ex.getMessage()));
        }

        return Result.success(droneRepository.save(drone.get()));
    }

    /**
     * Changes only the operational status of a drone.
     */
    @Override
    @Transactional
    public Result<Drone, ApplicationError> handle(ChangeDroneStatusCommand command) {
        var drone = droneRepository.findById(command.droneId());
        if (drone.isEmpty()) {
            return Result.failure(droneNotFound(command.droneId()));
        }

        drone.get().changeStatus(command.status());
        return Result.success(droneRepository.save(drone.get()));
    }

    /**
     * Changes the nozzle of a drone in a single transaction (DR-004): takes one unit of the
     * new nozzle, returns the retired one to the warehouse in the given state and installs
     * the new one in the drone.
     * Drone in flight -> 422 DRONE_INVALID_STATE. No installable units -> 422 INSUFFICIENT_STOCK.
     */
    @Override
    @Transactional
    public Result<Drone, ApplicationError> handle(ChangeDroneNozzleCommand command) {
        var drone = droneRepository.findById(command.droneId());
        if (drone.isEmpty()) {
            return Result.failure(droneNotFound(command.droneId()));
        }
        if (drone.get().isInFlight()) {
            return Result.failure(ApplicationError.invalidState(
                    DRONE,
                    "The nozzle of a drone in flight cannot be changed"));
        }

        var newNozzle = nozzleRepository.findById(command.nozzleId());
        if (newNozzle.isEmpty()) {
            return Result.failure(ApplicationError.notFound(NOZZLE, String.valueOf(command.nozzleId())));
        }
        if (!newNozzle.get().hasInstallableUnits()) {
            return Result.failure(insufficientStock(newNozzle.get()));
        }

        var currentNozzleId = drone.get().getNozzleId().id();
        newNozzle.get().takeOneUnit();

        if (currentNozzleId.equals(command.nozzleId())) {
            newNozzle.get().returnUnit(command.retiredState());
        } else {
            var currentNozzle = nozzleRepository.findById(currentNozzleId);
            if (currentNozzle.isPresent()) {
                currentNozzle.get().returnUnit(command.retiredState());
                nozzleRepository.save(currentNozzle.get());
            }
        }
        nozzleRepository.save(newNozzle.get());

        drone.get().installNozzle(new NozzleId(command.nozzleId()));
        return Result.success(droneRepository.save(drone.get()));
    }

    /**
     * Removes a drone from the fleet. Its nozzle returns to the warehouse as worn, because it
     * was already used. Its maintenance and incident history is deleted with it.
     * Drone in flight -> 409 DRONE_CONFLICT.
     */
    @Override
    @Transactional
    public Result<Long, ApplicationError> handle(DeleteDroneCommand command) {
        var drone = droneRepository.findById(command.droneId());
        if (drone.isEmpty()) {
            return Result.failure(droneNotFound(command.droneId()));
        }
        if (drone.get().isInFlight()) {
            return Result.failure(ApplicationError.conflict(
                    DRONE,
                    "A drone in flight cannot be deleted"));
        }

        var installedNozzle = nozzleRepository.findById(drone.get().getNozzleId().id());
        if (installedNozzle.isPresent()) {
            installedNozzle.get().returnUnit(NozzleUnitState.WORN);
            nozzleRepository.save(installedNozzle.get());
        }

        droneRepository.deleteById(command.droneId());
        return Result.success(command.droneId());
    }

    private ApplicationError droneNotFound(Long droneId) {
        return ApplicationError.notFound(DRONE, String.valueOf(droneId));
    }

    private ApplicationError insufficientStock(Nozzle nozzle) {
        return new ApplicationError(
                INSUFFICIENT_STOCK,
                "Insufficient stock for %s".formatted(NOZZLE),
                "Nozzle %d has no good or worn units to install".formatted(nozzle.getId()));
    }
}
