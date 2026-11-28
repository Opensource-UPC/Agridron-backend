package pe.com.agridron.flight.infrastructure.persistence.jpa.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pe.com.agridron.flight.domain.model.valueobjects.MissionStatus;
import pe.com.agridron.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * JPA persistence entity for a flight mission.
 */
@Entity
@Table(name = "mission")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MissionPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "parcel_id", nullable = false)
    private Long parcelId;

    @Column(name = "drone_id", nullable = false)
    private Long droneId;

    @Column(name = "nozzle_id", nullable = false)
    private Long nozzleId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "area_sprayed_hectares", precision = 12, scale = 4)
    private BigDecimal areaSprayedHectares;

    @Column(name = "incident_description", length = 2000)
    private String incidentDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MissionStatus status;

    public MissionPersistenceEntity(
            Long parcelId,
            Long droneId,
            Long nozzleId,
            String title,
            String description,
            Instant scheduledAt,
            Instant startedAt,
            Instant completedAt,
            BigDecimal areaSprayedHectares,
            String incidentDescription,
            MissionStatus status) {
        this.parcelId = parcelId;
        this.droneId = droneId;
        this.nozzleId = nozzleId;
        this.title = title;
        this.description = description;
        this.scheduledAt = scheduledAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.areaSprayedHectares = areaSprayedHectares;
        this.incidentDescription = incidentDescription;
        this.status = status;
    }

    public void update(
            Instant startedAt,
            Instant completedAt,
            BigDecimal areaSprayedHectares,
            String incidentDescription,
            MissionStatus status) {
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.areaSprayedHectares = areaSprayedHectares;
        this.incidentDescription = incidentDescription;
        this.status = status;
    }
}
