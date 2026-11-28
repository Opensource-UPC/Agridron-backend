

package pe.com.agridron.inventory.domain.model.aggregates;


import lombok.Getter;
import pe.com.agridron.inventory.domain.model.services.DomainValidation;
import pe.com.agridron.inventory.domain.model.valueobjects.DroneStatus;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleId;
import pe.com.agridron.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

import java.time.LocalDate;

/**
 * Drone of the fleet (aggregate root of Inventory & Resource Management).
 *
 * <p>Domain aggregate without JPA annotations (see ADR-003). Besides the registration, it
 * handles the update of its data, the status change, the nozzle change (DR-004), the
 * preventive maintenance (DR-005) and the removal from service because of a failure (DR-006).</p>
 */
@Getter
public class Drone extends AbstractDomainAggregateRoot<Drone> {

    private static final int SERIAL_NUMBER_MAX_LENGTH = 40;
    private static final int MODEL_MAX_LENGTH = 80;
    private static final int URL_IMG_MAX_LENGTH = 500;

    private Long id;
    private final String serialNumber;
    private String model;
    private int batteryLevel;
    private DroneStatus status;
    private NozzleId nozzleId;
    private Double tankCapacityLiters;
    private int flightHours;
    private LocalDate lastMaintenanceDate;
    private LocalDate nextMaintenanceDate;
    private String urlimg;

    private Drone(String serialNumber, String model, int batteryLevel, DroneStatus status,
                  NozzleId nozzleId, Double tankCapacityLiters, int flightHours,
                  LocalDate lastMaintenanceDate, LocalDate nextMaintenanceDate, String urlimg) {
        this.serialNumber = DomainValidation.requireText(serialNumber, "serialNumber", SERIAL_NUMBER_MAX_LENGTH);
        this.model = DomainValidation.requireText(model, "model", MODEL_MAX_LENGTH);
        this.batteryLevel = DomainValidation.requireBetween(batteryLevel, 0, 100, "batteryLevel");
        if (status == null) {
            throw new IllegalArgumentException("status is required");
        }
        this.status = status;
        if (nozzleId == null) {
            throw new IllegalArgumentException("nozzleId is required");
        }
        this.nozzleId = nozzleId;
        this.tankCapacityLiters = DomainValidation.requirePositive(tankCapacityLiters, "tankCapacityLiters");
        this.flightHours = DomainValidation.requireNonNegative(flightHours, "flightHours");
        requireMaintenanceDatesInOrder(lastMaintenanceDate, nextMaintenanceDate);
        this.lastMaintenanceDate = lastMaintenanceDate;
        this.nextMaintenanceDate = nextMaintenanceDate;
        this.urlimg = DomainValidation.optionalText(urlimg, URL_IMG_MAX_LENGTH, "urlimg");
    }

    /**
     * Registers a new drone in the fleet (DR-001): it starts available and with 0 flight hours.
     *
     * <p>Taking the nozzle unit is the responsibility of the command service, because the
     * nozzle is another aggregate.</p>
     */
    public static Drone register(String serialNumber, String model, int batteryLevel,
                                 NozzleId nozzleId, Double tankCapacityLiters,
                                 LocalDate lastMaintenanceDate, LocalDate nextMaintenanceDate,
                                 String urlimg) {
        return new Drone(serialNumber, model, batteryLevel, DroneStatus.AVAILABLE, nozzleId,
                tankCapacityLiters, 0, lastMaintenanceDate, nextMaintenanceDate, urlimg);
    }

    /**
     * Rebuilds an existing drone from what is saved in the database.
     */
    public static Drone reconstitute(Long id, String serialNumber, String model, int batteryLevel,
                                     DroneStatus status, NozzleId nozzleId, Double tankCapacityLiters,
                                     int flightHours, LocalDate lastMaintenanceDate,
                                     LocalDate nextMaintenanceDate, String urlimg) {
        var drone = new Drone(serialNumber, model, batteryLevel, status, nozzleId, tankCapacityLiters,
                flightHours, lastMaintenanceDate, nextMaintenanceDate, urlimg);
        drone.id = DomainValidation.requirePositive(id, "id");
        return drone;
    }

    /** Indicates whether the drone can be assigned to a mission. */
    public boolean isAvailable() {
        return status == DroneStatus.AVAILABLE;
    }

    public boolean isInFlight() {
        return status == DroneStatus.IN_FLIGHT;
    }

    public boolean isOutOfService() {
        return status == DroneStatus.OUT_OF_SERVICE;
    }

    /**
     * Replaces the editable data of the drone. The serial number, the nozzle and the flight
     * hours are not changed here: the nozzle has its own use case and the hours are only reset
     * with a preventive maintenance.
     *
     * @throws IllegalArgumentException if some data is invalid
     */
    public void updateDetails(String model,
                              int batteryLevel,
                              DroneStatus status,
                              Double tankCapacityLiters,
                              LocalDate lastMaintenanceDate,
                              LocalDate nextMaintenanceDate,
                              String urlimg) {
        var validatedModel = DomainValidation.requireText(model, "model", MODEL_MAX_LENGTH);
        var validatedBatteryLevel = DomainValidation.requireBetween(batteryLevel, 0, 100, "batteryLevel");
        if (status == null) {
            throw new IllegalArgumentException("status is required");
        }
        var validatedTankCapacity = DomainValidation.requirePositive(tankCapacityLiters, "tankCapacityLiters");
        requireMaintenanceDatesInOrder(lastMaintenanceDate, nextMaintenanceDate);
        var validatedUrlimg = DomainValidation.optionalText(urlimg, URL_IMG_MAX_LENGTH, "urlimg");

        this.model = validatedModel;
        this.batteryLevel = validatedBatteryLevel;
        this.status = status;
        this.tankCapacityLiters = validatedTankCapacity;
        this.lastMaintenanceDate = lastMaintenanceDate;
        this.nextMaintenanceDate = nextMaintenanceDate;
        this.urlimg = validatedUrlimg;
    }

    /**
     * Changes the operational status of the drone.
     *
     * @throws IllegalArgumentException if the status is {@code null}
     */
    public void changeStatus(DroneStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("status is required");
        }
        this.status = newStatus;
    }

    /**
     * Installs another nozzle in the drone (DR-004). It cannot be changed while in flight.
     *
     * @throws IllegalArgumentException if the nozzle is {@code null}
     * @throws IllegalStateException    if the drone is in flight
     */
    public void installNozzle(NozzleId newNozzleId) {
        if (newNozzleId == null) {
            throw new IllegalArgumentException("nozzleId is required");
        }
        if (isInFlight()) {
            throw new IllegalStateException("The nozzle of a drone in flight cannot be changed");
        }
        this.nozzleId = newNozzleId;
    }

    /**
     * Applies a preventive maintenance (DR-005): the maintenance date becomes the last service,
     * the next one is set and the flight hours counter goes back to 0.
     *
     * @throws IllegalArgumentException if the date is missing or the next service is earlier
     */
    public void registerPreventiveMaintenance(LocalDate maintenanceDate, LocalDate nextMaintenanceDate) {
        if (maintenanceDate == null) {
            throw new IllegalArgumentException("maintenanceDate is required");
        }
        requireMaintenanceDatesInOrder(maintenanceDate, nextMaintenanceDate);

        this.lastMaintenanceDate = maintenanceDate;
        this.nextMaintenanceDate = nextMaintenanceDate;
        this.flightHours = 0;
    }

    /**
     * Takes the drone out of service because of a failure (DR-006).
     */
    public void markOutOfService() {
        this.status = DroneStatus.OUT_OF_SERVICE;
    }

    /**
     * Sets the drone available again after its repair is registered (DR-006).
     */
    public void markAvailable() {
        this.status = DroneStatus.AVAILABLE;
    }

    private static void requireMaintenanceDatesInOrder(LocalDate last, LocalDate next) {
        if (last != null && next != null && next.isBefore(last)) {
            throw new IllegalArgumentException(
                    "nextMaintenanceDate must not be before lastMaintenanceDate");
        }
    }
}