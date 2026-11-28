package pe.com.agridron.inventory.infrastructure.persistence.jpa.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pe.com.agridron.inventory.domain.model.valueobjects.IncidentStatus;
import pe.com.agridron.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;

import java.time.LocalDate;

/**
 * Row of the {@code drone_incident} table.
 */
@Entity
@Table(name = "drone_incident")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DroneIncidentPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(nullable = false)
    private Long droneId;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    private LocalDate reportedAt;

    private LocalDate resolvedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IncidentStatus status;

    private Long repairRecordId;

    public DroneIncidentPersistenceEntity(Long droneId,
                                          String description,
                                          LocalDate reportedAt,
                                          LocalDate resolvedAt,
                                          IncidentStatus status,
                                          Long repairRecordId) {
        this.droneId = droneId;
        this.description = description;
        this.reportedAt = reportedAt;
        updateResolution(resolvedAt, status, repairRecordId);
    }

    /**
     * Copies the repair state of the aggregate. The drone, the description and the report date
     * do not change.
     */
    public void updateResolution(LocalDate resolvedAt, IncidentStatus status, Long repairRecordId) {
        this.resolvedAt = resolvedAt;
        this.status = status;
        this.repairRecordId = repairRecordId;
    }
}
