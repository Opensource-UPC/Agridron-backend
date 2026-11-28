package pe.com.agridron.inventory.domain.model.aggregates;

import lombok.Getter;
import pe.com.agridron.inventory.domain.model.services.DomainValidation;
import pe.com.agridron.inventory.domain.model.valueobjects.MaintenanceType;
import pe.com.agridron.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

import java.time.LocalDate;

/**
 * Record of the technical history of a drone (DR-005, TU-023).
 *
 * <p>It is history: once saved, it is not updated or deleted.</p>
 */
@Getter
public class MaintenanceRecord extends AbstractDomainAggregateRoot<MaintenanceRecord> {

    private static final int DESCRIPTION_MAX_LENGTH = 500;
    private static final int TECHNICIAN_MAX_LENGTH = 120;

    private Long id;
    private final Long droneId;
    private final LocalDate date;
    private final MaintenanceType type;
    private final String description;
    private final String technician;

    private MaintenanceRecord(Long droneId,
                              LocalDate date,
                              MaintenanceType type,
                              String description,
                              String technician) {
        this.droneId = DomainValidation.requirePositive(droneId, "droneId");
        this.date = DomainValidation.requireDate(date, "date");
        if (type == null) {
            throw new IllegalArgumentException("type is required");
        }
        this.type = type;
        this.description = DomainValidation.requireText(description, "description", DESCRIPTION_MAX_LENGTH);
        this.technician = DomainValidation.requireText(technician, "technician", TECHNICIAN_MAX_LENGTH);
    }

    /**
     * Registers a new maintenance (DR-005).
     *
     * @param today current date, used to reject a maintenance date in the future
     * @throws IllegalArgumentException if some data is invalid or the date is in the future
     */
    public static MaintenanceRecord register(Long droneId,
                                             LocalDate date,
                                             MaintenanceType type,
                                             String description,
                                             String technician,
                                             LocalDate today) {
        var maintenanceRecord = new MaintenanceRecord(droneId, date, type, description, technician);
        if (maintenanceRecord.date.isAfter(today)) {
            throw new IllegalArgumentException("date must not be in the future");
        }
        return maintenanceRecord;
    }

    /**
     * Rebuilds a record that already exists in the database.
     */
    public static MaintenanceRecord reconstitute(Long id,
                                                 Long droneId,
                                                 LocalDate date,
                                                 MaintenanceType type,
                                                 String description,
                                                 String technician) {
        var maintenanceRecord = new MaintenanceRecord(droneId, date, type, description, technician);
        maintenanceRecord.id = DomainValidation.requirePositive(id, "id");
        return maintenanceRecord;
    }

    public boolean isPreventive() {
        return type == MaintenanceType.PREVENTIVE;
    }
}
