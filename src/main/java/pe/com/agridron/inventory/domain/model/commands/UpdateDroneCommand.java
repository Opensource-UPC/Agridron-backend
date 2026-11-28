package pe.com.agridron.inventory.domain.model.commands;

import pe.com.agridron.inventory.domain.model.valueobjects.DroneStatus;

import java.time.LocalDate;

/**
 * Command to update the data of a drone ("Edit drone" form).
 *
 * <p>It does not include the serial number, the nozzle or the flight hours: the serial
 * number does not change, the nozzle has its own command and the hours are only reset with
 * a preventive maintenance.</p>
 *
 * @param droneId             drone to update
 * @param model               drone model
 * @param batteryLevel        battery level (0 to 100)
 * @param status              operational status
 * @param tankCapacityLiters  tank capacity in liters
 * @param lastMaintenanceDate last maintenance date (optional)
 * @param nextMaintenanceDate next maintenance date (optional)
 * @param urlimg              image URL (optional)
 */
public record UpdateDroneCommand(
        Long droneId,
        String model,
        int batteryLevel,
        DroneStatus status,
        Double tankCapacityLiters,
        LocalDate lastMaintenanceDate,
        LocalDate nextMaintenanceDate,
        String urlimg) {

    public UpdateDroneCommand {
        if (droneId == null || droneId <= 0) {
            throw new IllegalArgumentException("droneId must be positive");
        }
    }
}
