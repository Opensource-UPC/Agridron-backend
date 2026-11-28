package pe.com.agridron.inventory.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.agridron.inventory.application.commandservices.DroneIncidentCommandService;
import pe.com.agridron.inventory.application.internal.time.BusinessDate;
import pe.com.agridron.inventory.domain.model.aggregates.DroneIncident;
import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;
import pe.com.agridron.inventory.domain.model.commands.RegisterDroneRepairCommand;
import pe.com.agridron.inventory.domain.model.commands.ReportDroneIncidentCommand;
import pe.com.agridron.inventory.domain.model.valueobjects.IncidentStatus;
import pe.com.agridron.inventory.domain.model.valueobjects.MaintenanceType;
import pe.com.agridron.inventory.domain.repositories.DroneIncidentRepository;
import pe.com.agridron.inventory.domain.repositories.DroneRepository;
import pe.com.agridron.inventory.domain.repositories.MaintenanceRecordRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Implementation of the use cases for drone failures (DR-006).
 */
@Service
public class DroneIncidentCommandServiceImpl implements DroneIncidentCommandService {

    private static final String DRONE = "Drone";
    private static final String DRONE_INCIDENT = "Drone incident";

    private final DroneIncidentRepository droneIncidentRepository;
    private final DroneRepository droneRepository;
    private final MaintenanceRecordRepository maintenanceRecordRepository;

    public DroneIncidentCommandServiceImpl(DroneIncidentRepository droneIncidentRepository,
                                           DroneRepository droneRepository,
                                           MaintenanceRecordRepository maintenanceRecordRepository) {
        this.droneIncidentRepository = droneIncidentRepository;
        this.droneRepository = droneRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
    }

    /**
     * Reports a failure in a single transaction: creates the pending incident and sets the
     * drone out of service.
     * Drone already out of service -> 422 DRONE_INVALID_STATE.
     * Previous pending incident -> 409 DRONE_INCIDENT_CONFLICT.
     */
    @Override
    @Transactional
    public Result<DroneIncident, ApplicationError> handle(ReportDroneIncidentCommand command) {
        var drone = droneRepository.findById(command.droneId());
        if (drone.isEmpty()) {
            return Result.failure(ApplicationError.notFound(DRONE, String.valueOf(command.droneId())));
        }
        if (droneIncidentRepository.existsByDroneIdAndStatus(command.droneId(), IncidentStatus.REPORTED)) {
            return Result.failure(ApplicationError.conflict(
                    DRONE_INCIDENT,
                    "The drone already has an incident pending repair"));
        }
        if (drone.get().isOutOfService()) {
            return Result.failure(ApplicationError.invalidState(
                    DRONE,
                    "The drone is already out of service"));
        }

        DroneIncident incident;
        try {
            incident = DroneIncident.report(command.droneId(), command.description(), BusinessDate.today());
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("droneIncident", ex.getMessage()));
        }

        drone.get().markOutOfService();
        droneRepository.save(drone.get());
        return Result.success(droneIncidentRepository.save(incident));
    }

    /**
     * Registers the repair in a single transaction: creates the corrective maintenance,
     * closes the incident linking it to that maintenance and sets the drone available again.
     * Incident already repaired -> 422 DRONE_INCIDENT_INVALID_STATE.
     * Invalid data, a future date or a date before the report -> 400 VALIDATION_ERROR.
     */
    @Override
    @Transactional
    public Result<DroneIncident, ApplicationError> handle(RegisterDroneRepairCommand command) {
        var incident = droneIncidentRepository.findById(command.incidentId());
        if (incident.isEmpty()) {
            return Result.failure(ApplicationError.notFound(
                    DRONE_INCIDENT,
                    String.valueOf(command.incidentId())));
        }
        if (!incident.get().isPending()) {
            return Result.failure(ApplicationError.invalidState(
                    DRONE_INCIDENT,
                    "The incident is already resolved"));
        }

        var droneId = incident.get().getDroneId();
        var drone = droneRepository.findById(droneId);
        if (drone.isEmpty()) {
            return Result.failure(ApplicationError.notFound(DRONE, String.valueOf(droneId)));
        }

        MaintenanceRecord repairRecord;
        try {
            repairRecord = MaintenanceRecord.register(
                    droneId,
                    command.date(),
                    MaintenanceType.CORRECTIVE,
                    command.description(),
                    command.technician(),
                    BusinessDate.today());
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("repair", ex.getMessage()));
        }
        if (command.date().isBefore(incident.get().getReportedAt())) {
            return Result.failure(ApplicationError.validationError(
                    "date",
                    "The repair date must not be before the incident was reported"));
        }

        var savedRepairRecord = maintenanceRecordRepository.save(repairRecord);
        incident.get().resolve(command.date(), savedRepairRecord.getId());
        drone.get().markAvailable();
        droneRepository.save(drone.get());

        return Result.success(droneIncidentRepository.save(incident.get()));
    }
}
