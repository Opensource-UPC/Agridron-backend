package pe.com.agridron.flight.domain.model.aggregates;

import lombok.Getter;
import pe.com.agridron.flight.domain.events.MissionCancelledEvent;
import pe.com.agridron.flight.domain.events.MissionCompletedEvent;
import pe.com.agridron.flight.domain.events.MissionIncidentReportedEvent;
import pe.com.agridron.flight.domain.events.MissionRegisteredEvent;
import pe.com.agridron.flight.domain.events.MissionStartedEvent;
import pe.com.agridron.flight.domain.model.valueobjects.MissionStatus;
import pe.com.agridron.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Mission aggregate root – represents a single drone flight mission over a parcel.
 *
 * <p>A mission tracks the full lifecycle from scheduling through execution to
 * completion or cancellation, including any in-flight incidents.</p>
 */
@Getter
public class Mission extends AbstractDomainAggregateRoot<Mission> {

    private static final int TITLE_MAX = 200;
    private static final int DESCRIPTION_MAX = 2000;
    private static final int INCIDENT_MAX = 2000;

    private Long id;
    private Long parcelId;
    private Long droneId;
    private Long nozzleId;
    private String title;
    private String description;
    private Instant scheduledAt;
    private Instant startedAt;
    private Instant completedAt;
    private BigDecimal areaSprayedHectares;
    private String incidentDescription;
    private MissionStatus status;

    // -------------------------------------------------------------------------
    // Construction
    // -------------------------------------------------------------------------

    private Mission(
            Long parcelId,
            Long droneId,
            Long nozzleId,
            String title,
            String description,
            Instant scheduledAt) {
        this.parcelId = requirePositive(parcelId, "parcelId");
        this.droneId = requirePositive(droneId, "droneId");
        this.nozzleId = requirePositive(nozzleId, "nozzleId");
        this.title = requireText(title, "title", TITLE_MAX);
        this.description = truncateOrNull(description, DESCRIPTION_MAX);
        this.scheduledAt = Objects.requireNonNull(scheduledAt, "scheduledAt is required");
        this.status = MissionStatus.SCHEDULED;
    }

    /**
     * Creates a new scheduled mission.
     */
    public static Mission schedule(
            Long parcelId,
            Long droneId,
            Long nozzleId,
            String title,
            String description,
            Instant scheduledAt) {
        return new Mission(parcelId, droneId, nozzleId, title, description, scheduledAt);
    }

    /**
     * Reconstitutes a mission from persistence state.
     */
    public static Mission reconstitute(
            Long id,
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
        var m = new Mission(parcelId, droneId, nozzleId, title, description, scheduledAt);
        m.id = requirePositive(id, "id");
        m.startedAt = startedAt;
        m.completedAt = completedAt;
        m.areaSprayedHectares = areaSprayedHectares;
        m.incidentDescription = incidentDescription;
        m.status = Objects.requireNonNull(status, "status is required");
        return m;
    }

    // -------------------------------------------------------------------------
    // Post-creation callback
    // -------------------------------------------------------------------------

    /**
     * Registers the creation event. Called by the repository adapter after the id is assigned.
     */
    public void onCreated() {
        registerDomainEvent(MissionRegisteredEvent.from(this));
    }

    // -------------------------------------------------------------------------
    // Lifecycle commands
    // -------------------------------------------------------------------------

    /**
     * Transitions the mission from SCHEDULED to IN_PROGRESS.
     *
     * @throws IllegalStateException when the mission is not in SCHEDULED status
     */
    public void start() {
        requireStatus(MissionStatus.SCHEDULED, "start");
        this.status = MissionStatus.IN_PROGRESS;
        this.startedAt = Instant.now();
        registerDomainEvent(MissionStartedEvent.from(this));
    }

    /**
     * Transitions the mission from IN_PROGRESS to COMPLETED and records the sprayed area.
     *
     * @param areaSprayedHectares the area that was actually sprayed; must be positive
     * @throws IllegalStateException when the mission is not IN_PROGRESS
     */
    public void complete(BigDecimal areaSprayedHectares) {
        requireStatus(MissionStatus.IN_PROGRESS, "complete");
        if (areaSprayedHectares == null || areaSprayedHectares.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("areaSprayedHectares must be positive");
        }
        this.areaSprayedHectares = areaSprayedHectares;
        this.completedAt = Instant.now();
        this.status = MissionStatus.COMPLETED;
        registerDomainEvent(MissionCompletedEvent.from(this));
    }

    /**
     * Cancels a mission that is still SCHEDULED or IN_PROGRESS.
     *
     * @throws IllegalStateException when the mission is already COMPLETED or CANCELLED
     */
    public void cancel() {
        if (status == MissionStatus.COMPLETED || status == MissionStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Cannot cancel a mission in status %s".formatted(status));
        }
        this.status = MissionStatus.CANCELLED;
        registerDomainEvent(MissionCancelledEvent.from(this));
    }

    /**
     * Attaches an incident description to an IN_PROGRESS mission.
     *
     * @param description a non-blank description of the incident
     * @throws IllegalStateException when the mission is not IN_PROGRESS
     */
    public void reportIncident(String description) {
        requireStatus(MissionStatus.IN_PROGRESS, "report incident on");
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("incident description is required");
        }
        this.incidentDescription = truncateOrNull(description, INCIDENT_MAX);
        registerDomainEvent(MissionIncidentReportedEvent.from(this));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void requireStatus(MissionStatus expected, String operation) {
        if (this.status != expected) {
            throw new IllegalStateException(
                    "Cannot %s a mission in status %s (expected %s)".formatted(
                            operation, status, expected));
        }
    }

    private static Long requirePositive(Long value, String field) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("%s must be a positive number".formatted(field));
        }
        return value;
    }

    private static String requireText(String value, String field, int maxLen) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("%s is required".formatted(field));
        }
        if (value.length() > maxLen) {
            throw new IllegalArgumentException(
                    "%s must not exceed %d characters".formatted(field, maxLen));
        }
        return value;
    }

    private static String truncateOrNull(String value, int maxLen) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.length() > maxLen ? value.substring(0, maxLen) : value;
    }
}
