package pe.com.agridron.inventory.domain.model.aggregates;

import org.junit.jupiter.api.Test;
import pe.com.agridron.inventory.domain.model.valueobjects.IncidentStatus;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DroneIncidentTest {

    private static final LocalDate REPORTED_AT = LocalDate.of(2026, 11, 20);

    @Test
    void reportsAnIncidentPendingRepair() {
        var incident = DroneIncident.report(1L, "El motor 3 no responde", REPORTED_AT);

        assertThat(incident.getStatus()).isEqualTo(IncidentStatus.REPORTED);
        assertThat(incident.isPending()).isTrue();
        assertThat(incident.getResolvedAt()).isNull();
        assertThat(incident.getRepairRecordId()).isNull();
    }

    @Test
    void resolvesTheIncidentWithItsRepairRecord() {
        var incident = DroneIncident.report(1L, "El motor 3 no responde", REPORTED_AT);

        incident.resolve(LocalDate.of(2026, 11, 28), 4L);

        assertThat(incident.getStatus()).isEqualTo(IncidentStatus.RESOLVED);
        assertThat(incident.getResolvedAt()).isEqualTo(LocalDate.of(2026, 11, 28));
        assertThat(incident.getRepairRecordId()).isEqualTo(4L);
    }

    @Test
    void rejectsARepairDateBeforeTheReport() {
        var incident = DroneIncident.report(1L, "El motor 3 no responde", REPORTED_AT);

        assertThatThrownBy(() -> incident.resolve(LocalDate.of(2026, 11, 19), 4L))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(incident.isPending()).isTrue();
    }

    @Test
    void rejectsResolvingAnIncidentTwice() {
        var incident = DroneIncident.report(1L, "El motor 3 no responde", REPORTED_AT);
        incident.resolve(LocalDate.of(2026, 11, 28), 4L);

        assertThatThrownBy(() -> incident.resolve(LocalDate.of(2026, 11, 29), 5L))
                .isInstanceOf(IllegalStateException.class);
    }
}
