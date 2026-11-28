package pe.com.agridron.inventory.domain.model.commands;


import java.time.LocalDate;

/**
 * Command to register a new drone in the fleet (DR-001).
 *
 * <p>It has no status or flight hours: a new drone always starts available and with 0
 * hours. The maintenance dates and the image are optional.</p>
 *
 * @param serialNumber        serial number, unique in the fleet
 * @param model               drone model
 * @param batteryLevel        battery level (0 to 100)
 * @param nozzleId            initial nozzle installed in the drone
 * @param tankCapacityLiters  tank capacity in liters
 * @param lastMaintenanceDate last maintenance date (optional)
 * @param nextMaintenanceDate next maintenance date (optional)
 * @param urlimg              URL of the drone image (optional)
 */
public record CreateDroneCommand(
        String serialNumber,
        String model,
        int batteryLevel,
        Long nozzleId,
        Double tankCapacityLiters,
        LocalDate lastMaintenanceDate,
        LocalDate nextMaintenanceDate,
        String urlimg) {

    public CreateDroneCommand {
        if (serialNumber == null || serialNumber.isBlank()) {
            throw new IllegalArgumentException("serialNumber is required");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("model is required");
        }
        if (nozzleId == null || nozzleId <= 0) {
            throw new IllegalArgumentException("nozzleId must be positive");
        }
        if (tankCapacityLiters == null || tankCapacityLiters <= 0) {
            throw new IllegalArgumentException("tankCapacityLiters must be positive");
        }
    }
}