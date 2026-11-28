package pe.com.agridron.inventory.application.internal.commandservices;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.agridron.inventory.domain.model.aggregates.Drone;
import pe.com.agridron.inventory.domain.model.aggregates.Nozzle;
import pe.com.agridron.inventory.domain.model.commands.ChangeDroneNozzleCommand;
import pe.com.agridron.inventory.domain.model.commands.DeleteDroneCommand;
import pe.com.agridron.inventory.domain.model.commands.UpdateDroneCommand;
import pe.com.agridron.inventory.domain.model.valueobjects.DroneStatus;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleId;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleStock;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleUnitState;
import pe.com.agridron.inventory.domain.repositories.DroneRepository;
import pe.com.agridron.inventory.domain.repositories.NozzleRepository;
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

/**
 * Tests of the use cases for updating drones, changing their nozzle and removing them.
 */
@ExtendWith(MockitoExtension.class)
class DroneManagementCommandServiceTest {

    @Mock
    private DroneRepository droneRepository;

    @Mock
    private NozzleRepository nozzleRepository;

    @InjectMocks
    private DroneCommandServiceImpl service;

    @Test
    void updatesTheEditableDataOfADrone() {
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.AVAILABLE, 3L)));
        when(droneRepository.save(any(Drone.class))).thenAnswer(returnsFirstArg());

        var command = new UpdateDroneCommand(
                1L,
                "RTX-7000",
                80,
                DroneStatus.MAINTENANCE,
                40.0,
                null,
                null,
                null);
        var result = service.handle(command);

        assertThat(result.isSuccess()).isTrue();
        var updated = result.toOptional().orElseThrow();
        assertThat(updated.getModel()).isEqualTo("RTX-7000");
        assertThat(updated.getStatus()).isEqualTo(DroneStatus.MAINTENANCE);
    }

    @Test
    void returnsNotFoundWhenUpdatingAMissingDrone() {
        when(droneRepository.findById(99L)).thenReturn(Optional.empty());

        var command = new UpdateDroneCommand(99L, "RTX-7000", 80, DroneStatus.AVAILABLE, 40.0, null, null, null);
        var result = service.handle(command);

        assertThat(errorCodeOf(result)).isEqualTo("DRONE_NOT_FOUND");
    }

    @Test
    void changesTheNozzleAndMovesOneUnitInEachDirection() {
        var newNozzle = nozzle(5L, new NozzleStock(4, 0, 0));
        var retiredNozzle = nozzle(3L, new NozzleStock(2, 0, 0));
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.AVAILABLE, 3L)));
        when(nozzleRepository.findById(5L)).thenReturn(Optional.of(newNozzle));
        when(nozzleRepository.findById(3L)).thenReturn(Optional.of(retiredNozzle));
        when(droneRepository.save(any(Drone.class))).thenAnswer(returnsFirstArg());

        var result = service.handle(new ChangeDroneNozzleCommand(1L, 5L, NozzleUnitState.WORN));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.toOptional().orElseThrow().getNozzleId()).isEqualTo(new NozzleId(5L));
        assertThat(newNozzle.getStock()).isEqualTo(new NozzleStock(3, 0, 0));
        assertThat(retiredNozzle.getStock()).isEqualTo(new NozzleStock(2, 1, 0));
    }

    @Test
    void rejectsChangingTheNozzleOfADroneInFlight() {
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.IN_FLIGHT, 3L)));

        var result = service.handle(new ChangeDroneNozzleCommand(1L, 5L, NozzleUnitState.GOOD));

        assertThat(errorCodeOf(result)).isEqualTo("DRONE_INVALID_STATE");
        verify(nozzleRepository, never()).save(any(Nozzle.class));
        verify(droneRepository, never()).save(any(Drone.class));
    }

    @Test
    void rejectsANozzleWithoutInstallableUnits() {
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.AVAILABLE, 3L)));
        when(nozzleRepository.findById(5L)).thenReturn(Optional.of(nozzle(5L, new NozzleStock(0, 0, 4))));

        var result = service.handle(new ChangeDroneNozzleCommand(1L, 5L, NozzleUnitState.GOOD));

        assertThat(errorCodeOf(result)).isEqualTo("INSUFFICIENT_STOCK");
        verify(nozzleRepository, never()).save(any(Nozzle.class));
    }

    @Test
    void deletesADroneAndReturnsItsNozzleAsWorn() {
        var installedNozzle = nozzle(3L, new NozzleStock(2, 0, 0));
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.AVAILABLE, 3L)));
        when(nozzleRepository.findById(3L)).thenReturn(Optional.of(installedNozzle));

        var result = service.handle(new DeleteDroneCommand(1L));

        assertThat(result.isSuccess()).isTrue();
        assertThat(installedNozzle.getStock()).isEqualTo(new NozzleStock(2, 1, 0));
        verify(droneRepository).deleteById(1L);
    }

    @Test
    void rejectsDeletingADroneInFlight() {
        when(droneRepository.findById(1L)).thenReturn(Optional.of(drone(1L, DroneStatus.IN_FLIGHT, 3L)));

        var result = service.handle(new DeleteDroneCommand(1L));

        assertThat(errorCodeOf(result)).isEqualTo("DRONE_CONFLICT");
        verify(droneRepository, never()).deleteById(any());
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

    private static Nozzle nozzle(Long id, NozzleStock stock) {
        return Nozzle.reconstitute(id, "flat-fan", 5.0, stock);
    }

    private static String errorCodeOf(Result<?, ApplicationError> result) {
        if (result instanceof Result.Failure<?, ApplicationError> failure) {
            return failure.error().code();
        }
        return null;
    }
}
