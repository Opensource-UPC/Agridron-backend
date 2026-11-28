package pe.com.agridron.inventory.domain.model.aggregates;

import lombok.Getter;
import pe.com.agridron.inventory.domain.model.services.DomainValidation;
import pe.com.agridron.inventory.domain.model.valueobjects.IncidentStatus;
import pe.com.agridron.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

import java.time.LocalDate;

/**
 * Mechanical failure reported on a drone (DR-006, TU-027).
 *
 * <p>It starts pending ({@code REPORTED}) and is closed ({@code RESOLVED}) when the repair
 * is registered, which is linked to a corrective maintenance.</p>
 */
@Getter
public class DroneIncident extends AbstractDomainAggregateRoot<DroneIncident> {

    private static final int DESCRIPTION_MAX_LENGTH = 500;

    private Long id;
    private final Long droneId;
    private final String description;
    private final LocalDate reportedAt;
    private LocalDate resolvedAt;
    private IncidentStatus status;
    private Long repairRecordId;

    private DroneIncident(Long droneId, String description, LocalDate reportedAt) {
        this.droneId = DomainValidation.requirePositive(droneId, "droneId");
        this.description = DomainValidation.requireText(description, "description", DESCRIPTION_MAX_LENGTH);
        this.reportedAt = DomainValidation.requireDate(reportedAt, "reportedAt");
    }

    /**
     * Reports a new failure, pending repair.
     *
     * @throws IllegalArgumentException if some data is invalid
     */
    public static DroneIncident report(Long droneId, String description, LocalDate reportedAt) {
        var incident = new DroneIncident(droneId, description, reportedAt);
        incident.status = IncidentStatus.REPORTED;
        return incident;
    }

    /**
     * Rebuilds an incident that already exists in the database.
     */
    public static DroneIncident reconstitute(Long id,
                                             Long droneId,
                                             String description,
                                             LocalDate reportedAt,
                                             LocalDate resolvedAt,
                                             IncidentStatus status,
                                             Long repairRecordId) {
        var incident = new DroneIncident(droneId, description, reportedAt);
        if (status == null) {
            throw new IllegalArgumentException("status is required");
        }
        incident.id = DomainValidation.requirePositive(id, "id");
        incident.resolvedAt = resolvedAt;
        incident.status = status;
        incident.repairRecordId = repairRecordId;
        return incident;
    }

    public boolean isPending() {
        return status == IncidentStatus.REPORTED;
    }

    /**
     * Closes the incident with the registered repair.
     *
     * @param resolvedAt     repair date, not before the report
     * @param repairRecordId corrective maintenance that documents the repair
     * @throws IllegalStateException    if the incident was already repaired
     * @throws IllegalArgumentException if the date or the record are invalid
     */
    public void resolve(LocalDate resolvedAt, Long repairRecordId) {
        if (!isPending()) {
            throw new IllegalStateException("The incident is already resolved");
        }
        DomainValidation.requireDate(resolvedAt, "resolvedAt");
        if (resolvedAt.isBefore(reportedAt)) {
            throw new IllegalArgumentException("resolvedAt must not be before reportedAt");
        }
        var validatedRepairRecordId = DomainValidation.requirePositive(repairRecordId, "repairRecordId");

        this.resolvedAt = resolvedAt;
        this.status = IncidentStatus.RESOLVED;
        this.repairRecordId = validatedRepairRecordId;
    }
}
