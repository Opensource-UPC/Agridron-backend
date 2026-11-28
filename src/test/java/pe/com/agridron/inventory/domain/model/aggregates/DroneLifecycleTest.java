package pe.com.agridron.inventory.domain.model.aggregates;

import org.junit.jupiter.api.Test;
import pe.com.agridron.inventory.domain.model.valueobjects.DroneStatus;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleId;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DroneLifecycleTest {

    private static Drone droneWithStatus(DroneStatus status) {
        return Drone.reconstitute(
                1L,
                "DRN-2026-0101",
                "RTX-6030",
                36,
                status,
                new NozzleId(3L),
                35.0,
                42,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 11, 1),
                null);
    }

    @Test
    void updatesTheEditableDataButKeepsSerialNumberNozzleAndFlightHours() {
        var drone = droneWithStatus(DroneStatus.AVAILABLE);

        drone.updateDetails(
                "RTX-7000",
                80,
                DroneStatus.MAINTENANCE,
                40.0,
                LocalDate.of(2026, 11, 4),
                LocalDate.of(2027, 1, 5),
                "https://img/drone.png");

        assertThat(drone.getModel()).isEqualTo("RTX-7000");
        assertThat(drone.getBatteryLevel()).isEqualTo(80);
        assertThat(drone.getStatus()).isEqualTo(DroneStatus.MAINTENANCE);
        assertThat(drone.getTankCapacityLiters()).isEqualTo(40.0);
        assertThat(drone.getSerialNumber()).isEqualTo("DRN-2026-0101");
        assertThat(drone.getNozzleId()).isEqualTo(new NozzleId(3L));
        assertThat(drone.getFlightHours()).isEqualTo(42);
    }

    @Test
    void rejectsInvalidDataOnUpdateWithoutChangingTheDrone() {
        var drone = droneWithStatus(DroneStatus.AVAILABLE);

        assertThatThrownBy(() -> drone.updateDetails("RTX-7000", 150, DroneStatus.AVAILABLE, 40.0, null, null, null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(drone.getModel()).isEqualTo("RTX-6030");
        assertThat(drone.getBatteryLevel()).isEqualTo(36);
    }

    @Test
    void installsAnotherNozzleWhenTheDroneIsNotInFlight() {
        var drone = droneWithStatus(DroneStatus.AVAILABLE);

        drone.installNozzle(new NozzleId(5L));

        assertThat(drone.getNozzleId()).isEqualTo(new NozzleId(5L));
    }

    @Test
    void rejectsChangingTheNozzleOfADroneInFlight() {
        var drone = droneWithStatus(DroneStatus.IN_FLIGHT);

        assertThatThrownBy(() -> drone.installNozzle(new NozzleId(5L)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void preventiveMaintenanceUpdatesServiceDatesAndResetsFlightHours() {
        var drone = droneWithStatus(DroneStatus.AVAILABLE);

        drone.registerPreventiveMaintenance(LocalDate.of(2026, 11, 28), LocalDate.of(2027, 2, 28));

        assertThat(drone.getLastMaintenanceDate()).isEqualTo(LocalDate.of(2026, 11, 28));
        assertThat(drone.getNextMaintenanceDate()).isEqualTo(LocalDate.of(2027, 2, 28));
        assertThat(drone.getFlightHours()).isZero();
    }

    @Test
    void marksTheDroneOutOfServiceAndAvailableAgain() {
        var drone = droneWithStatus(DroneStatus.AVAILABLE);

        drone.markOutOfService();
        assertThat(drone.isOutOfService()).isTrue();

        drone.markAvailable();
        assertThat(drone.isAvailable()).isTrue();
    }
}
