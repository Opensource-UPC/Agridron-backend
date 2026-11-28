package pe.com.agridron.inventory.application.internal.commandservices;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.agridron.inventory.application.internal.time.BusinessDate;
import pe.com.agridron.inventory.domain.model.aggregates.Drone;
import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;
import pe.com.agridron.inventory.domain.model.commands.CreateMaintenanceRecordCommand;
import pe.com.agridron.inventory.domain.model.valueobjects.DroneStatus;
import pe.com.agridron.inventory.domain.model.valueobjects.MaintenanceType;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleId;
import pe.com.agridron.inventory.domain.repositories.DroneRepository;
import pe.com.agridron.inventory.domain.repositories.MaintenanceRecordRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaintenanceRecordCommandServiceImplTest {

    @Mock
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Mock
    private DroneRepository droneRepository;

    @InjectMocks
    private MaintenanceRecordCommandServiceImpl service;

    @Test
    void preventiveMaintenanceUpdatesTheDroneInTheSameOperation() {
        var today = BusinessDate.today();
        var nextService = today.plusMonths(3);
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.AVAILABLE, 3L)));
        when(maintenanceRecordRepository.save(any(MaintenanceRecord.class))).thenAnswer(returnsFirstArg());

        var command = new CreateMaintenanceRecordCommand(
                1L,
                today,
                MaintenanceType.PREVENTIVE,
                "Calibración de sensores",
                "Carlos Rojas",
                nextService);
        var result = service.handle(command);

        assertThat(result.isSuccess()).isTrue();
        var savedDrone = ArgumentCaptor.forClass(Drone.class);
        verify(droneRepository).save(savedDrone.capture());
        assertThat(savedDrone.getValue().getLastMaintenanceDate()).isEqualTo(today);
        assertThat(savedDrone.getValue().getNextMaintenanceDate()).isEqualTo(nextService);
        assertThat(savedDrone.getValue().getFlightHours()).isZero();
    }

    @Test
    void correctiveMaintenanceDoesNotChangeTheDrone() {
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.AVAILABLE, 3L)));
        when(maintenanceRecordRepository.save(any(MaintenanceRecord.class))).thenAnswer(returnsFirstArg());

        var command = new CreateMaintenanceRecordCommand(
                1L,
                BusinessDate.today(),
                MaintenanceType.CORRECTIVE,
                "Cambio de hélice",
                "Carlos Rojas",
                null);
        var result = service.handle(command);

        assertThat(result.isSuccess()).isTrue();
        verify(droneRepository, never()).save(any(Drone.class));
    }

    @Test
    void preventiveMaintenanceRequiresTheNextServiceDate() {
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.AVAILABLE, 3L)));

        var command = new CreateMaintenanceRecordCommand(
                1L,
                BusinessDate.today(),
                MaintenanceType.PREVENTIVE,
                "Calibración de sensores",
                "Carlos Rojas",
                null);
        var result = service.handle(command);

        assertThat(errorCodeOf(result)).isEqualTo("VALIDATION_ERROR");
        verify(maintenanceRecordRepository, never()).save(any(MaintenanceRecord.class));
        verify(droneRepository, never()).save(any(Drone.class));
    }

    @Test
    void rejectsAMaintenanceDateInTheFuture() {
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.AVAILABLE, 3L)));

        var command = new CreateMaintenanceRecordCommand(
                1L,
                BusinessDate.today().plusDays(1),
                MaintenanceType.CORRECTIVE,
                "Cambio de hélice",
                "Carlos Rojas",
                null);
        var result = service.handle(command);

        assertThat(errorCodeOf(result)).isEqualTo("VALIDATION_ERROR");
        verify(maintenanceRecordRepository, never()).save(any(MaintenanceRecord.class));
    }

    private static Drone drone(Long id, DroneStatus status, Long nozzleId) {
        return Drone.reconstitute(
                id,
                "DRN-2026-0101",
                "RTX-6030",
                36,
                status,
                new NozzleId(nozzleId),
                35.0,
                42,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 11, 1),
                null);
    }

    private static String errorCodeOf(Result<?, ApplicationError> result) {
        if (result instanceof Result.Failure<?, ApplicationError> failure) {
            return failure.error().code();
        }
        return null;
    }
}
