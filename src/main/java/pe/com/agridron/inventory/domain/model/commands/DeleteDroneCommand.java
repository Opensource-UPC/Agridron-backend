package pe.com.agridron.inventory.domain.model.commands;

/**
 * Command to remove a drone from the fleet.
 *
 * @param droneId drone to delete
 */
public record DeleteDroneCommand(Long droneId) {

    public DeleteDroneCommand {
        if (droneId == null || droneId <= 0) {
            throw new IllegalArgumentException("droneId must be positive");
        }
    }
}
