package pe.com.agridron.inventory.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.agridron.inventory.application.commandservices.MaintenanceRecordCommandService;
import pe.com.agridron.inventory.application.internal.time.BusinessDate;
import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;
import pe.com.agridron.inventory.domain.model.commands.CreateMaintenanceRecordCommand;
import pe.com.agridron.inventory.domain.repositories.DroneRepository;
import pe.com.agridron.inventory.domain.repositories.MaintenanceRecordRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Implementation of the use cases for the technical history of the drones.
 */
@Service
public class MaintenanceRecordCommandServiceImpl implements MaintenanceRecordCommandService {

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final DroneRepository droneRepository;

    public MaintenanceRecordCommandServiceImpl(MaintenanceRecordRepository maintenanceRecordRepository,
                                               DroneRepository droneRepository) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.droneRepository = droneRepository;
    }

    /**
     * Registers a maintenance in a single transaction (DR-005).
     *
     * <p>A preventive maintenance updates the last and next service dates of the drone and
     * resets its flight hours, so it requires the next service date. A corrective one is only
     * added to the history.</p>
     *
     * Missing drone -> 404 DRONE_NOT_FOUND. Invalid data or a future date -> 400 VALIDATION_ERROR.
     */
    @Override
    @Transactional
    public Result<MaintenanceRecord, ApplicationError> handle(CreateMaintenanceRecordCommand command) {
        var drone = droneRepository.findById(command.droneId());
        if (drone.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Drone", String.valueOf(command.droneId())));
        }

        MaintenanceRecord maintenanceRecord;
        try {
            maintenanceRecord = MaintenanceRecord.register(
                    command.droneId(),
                    command.date(),
                    command.type(),
                    command.description(),
                    command.technician(),
                    BusinessDate.today());
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("maintenanceRecord", ex.getMessage()));
        }

        if (maintenanceRecord.isPreventive()) {
            if (command.nextMaintenanceDate() == null) {
                return Result.failure(ApplicationError.validationError(
                        "nextMaintenanceDate",
                        "nextMaintenanceDate is required for a preventive maintenance"));
            }
            try {
                drone.get().registerPreventiveMaintenance(
                        maintenanceRecord.getDate(),
                        command.nextMaintenanceDate());
            } catch (IllegalArgumentException ex) {
                return Result.failure(ApplicationError.validationError("maintenanceRecord", ex.getMessage()));
            }
            droneRepository.save(drone.get());
        }

        return Result.success(maintenanceRecordRepository.save(maintenanceRecord));
    }
}
