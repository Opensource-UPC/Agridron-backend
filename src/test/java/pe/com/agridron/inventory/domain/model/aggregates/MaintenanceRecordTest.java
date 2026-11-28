package pe.com.agridron.inventory.domain.model.aggregates;

import org.junit.jupiter.api.Test;
import pe.com.agridron.inventory.domain.model.valueobjects.MaintenanceType;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MaintenanceRecordTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Test
    void registersAPreventiveMaintenance() {
        var maintenanceRecord = MaintenanceRecord.register(
                1L,
                TODAY,
                MaintenanceType.PREVENTIVE,
                "Calibración de sensores",
                "Carlos Rojas",
                TODAY);

        assertThat(maintenanceRecord.getDroneId()).isEqualTo(1L);
        assertThat(maintenanceRecord.isPreventive()).isTrue();
    }

    @Test
    void rejectsAMaintenanceDateInTheFuture() {
        assertThatThrownBy(() -> MaintenanceRecord.register(
                1L,
                TODAY.plusDays(1),
                MaintenanceType.CORRECTIVE,
                "Cambio de hélice",
                "Carlos Rojas",
                TODAY))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("future");
    }

    @Test
    void rejectsAMissingTechnician() {
        assertThatThrownBy(() -> MaintenanceRecord.register(
                1L,
                TODAY,
                MaintenanceType.CORRECTIVE,
                "Cambio de hélice",
                "",
                TODAY))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("technician");
    }
}
