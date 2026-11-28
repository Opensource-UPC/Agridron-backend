package pe.com.agridron.inventory.infrastructure.persistence.jpa.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pe.com.agridron.inventory.domain.model.valueobjects.MaintenanceType;
import pe.com.agridron.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;

import java.time.LocalDate;

/**
 * Row of the {@code maintenance_record} table. It has no update method because the technical
 * history is not edited.
 */
@Entity
@Table(name = "maintenance_record")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MaintenanceRecordPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(nullable = false)
    private Long droneId;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MaintenanceType type;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, length = 120)
    private String technician;

    public MaintenanceRecordPersistenceEntity(Long droneId,
                                              LocalDate date,
                                              MaintenanceType type,
                                              String description,
                                              String technician) {
        this.droneId = droneId;
        this.date = date;
        this.type = type;
        this.description = description;
        this.technician = technician;
    }
}
