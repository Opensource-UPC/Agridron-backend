package pe.com.agridron.inventory.application.internal.commandservices;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.agridron.inventory.application.internal.time.BusinessDate;
import pe.com.agridron.inventory.domain.model.aggregates.Drone;
import pe.com.agridron.inventory.domain.model.aggregates.DroneIncident;
import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;
import pe.com.agridron.inventory.domain.model.commands.RegisterDroneRepairCommand;
import pe.com.agridron.inventory.domain.model.commands.ReportDroneIncidentCommand;
import pe.com.agridron.inventory.domain.model.valueobjects.DroneStatus;
import pe.com.agridron.inventory.domain.model.valueobjects.IncidentStatus;
import pe.com.agridron.inventory.domain.model.valueobjects.MaintenanceType;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleId;
import pe.com.agridron.inventory.domain.repositories.DroneIncidentRepository;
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
class DroneIncidentCommandServiceImplTest {

    @Mock
    private DroneIncidentRepository droneIncidentRepository;

    @Mock
    private DroneRepository droneRepository;

    @Mock
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @InjectMocks
    private DroneIncidentCommandServiceImpl service;

    @Test
    void reportingAFailureSetsTheDroneOutOfService() {
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.AVAILABLE, 3L)));
        when(droneIncidentRepository.existsByDroneIdAndStatus(1L, IncidentStatus.REPORTED)).thenReturn(false);
        when(droneIncidentRepository.save(any(DroneIncident.class))).thenAnswer(returnsFirstArg());

        var result = service.handle(new ReportDroneIncidentCommand(1L, "El motor 3 no responde"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.toOptional().orElseThrow().isPending()).isTrue();
        var savedDrone = ArgumentCaptor.forClass(Drone.class);
        verify(droneRepository).save(savedDrone.capture());
        assertThat(savedDrone.getValue().getStatus()).isEqualTo(DroneStatus.OUT_OF_SERVICE);
    }

    @Test
    void rejectsASecondPendingIncidentForTheSameDrone() {
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.OUT_OF_SERVICE, 3L)));
        when(droneIncidentRepository.existsByDroneIdAndStatus(1L, IncidentStatus.REPORTED)).thenReturn(true);

        var result = service.handle(new ReportDroneIncidentCommand(1L, "Otra falla"));

        assertThat(errorCodeOf(result)).isEqualTo("DRONE_INCIDENT_CONFLICT");
        verify(droneIncidentRepository, never()).save(any(DroneIncident.class));
    }

    @Test
    void registeringTheRepairCreatesACorrectiveRecordAndSetsTheDroneAvailable() {
        var today = BusinessDate.today();
        var incident = DroneIncident.reconstitute(
                7L,
                1L,
                "El motor 3 no responde",
                today.minusDays(2),
                null,
                IncidentStatus.REPORTED,
                null);
        when(droneIncidentRepository.findById(7L)).thenReturn(Optional.of(incident));
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.OUT_OF_SERVICE, 3L)));
        when(maintenanceRecordRepository.save(any(MaintenanceRecord.class)))
                .thenReturn(MaintenanceRecord.reconstitute(
                        4L,
                        1L,
                        today,
                        MaintenanceType.CORRECTIVE,
                        "Reemplazo del motor 3",
                        "Carlos Rojas"));
        when(droneIncidentRepository.save(any(DroneIncident.class))).thenAnswer(returnsFirstArg());

        var command = new RegisterDroneRepairCommand(7L, today, "Reemplazo del motor 3", "Carlos Rojas");
        var result = service.handle(command);

        assertThat(result.isSuccess()).isTrue();
        var resolved = result.toOptional().orElseThrow();
        assertThat(resolved.getStatus()).isEqualTo(IncidentStatus.RESOLVED);
        assertThat(resolved.getRepairRecordId()).isEqualTo(4L);

        var savedRecord = ArgumentCaptor.forClass(MaintenanceRecord.class);
        verify(maintenanceRecordRepository).save(savedRecord.capture());
        assertThat(savedRecord.getValue().getType()).isEqualTo(MaintenanceType.CORRECTIVE);

        var savedDrone = ArgumentCaptor.forClass(Drone.class);
        verify(droneRepository).save(savedDrone.capture());
        assertThat(savedDrone.getValue().getStatus()).isEqualTo(DroneStatus.AVAILABLE);
    }

    @Test
    void rejectsARepairDateBeforeTheReport() {
        var today = BusinessDate.today();
        var incident = DroneIncident.reconstitute(
                7L,
                1L,
                "El motor 3 no responde",
                today,
                null,
                IncidentStatus.REPORTED,
                null);
        when(droneIncidentRepository.findById(7L)).thenReturn(Optional.of(incident));
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.OUT_OF_SERVICE, 3L)));

        var command = new RegisterDroneRepairCommand(7L, today.minusDays(1), "Reemplazo", "Carlos Rojas");
        var result = service.handle(command);

        assertThat(errorCodeOf(result)).isEqualTo("VALIDATION_ERROR");
        verify(maintenanceRecordRepository, never()).save(any(MaintenanceRecord.class));
        verify(droneRepository, never()).save(any(Drone.class));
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
