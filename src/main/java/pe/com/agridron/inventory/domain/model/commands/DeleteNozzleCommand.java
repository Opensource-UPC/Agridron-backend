package pe.com.agridron.inventory.domain.model.commands;

/**
 * Command to delete a nozzle from the catalog.
 *
 * @param nozzleId nozzle to delete
 */
public record DeleteNozzleCommand(Long nozzleId) {

    public DeleteNozzleCommand {
        if (nozzleId == null || nozzleId <= 0) {
            throw new IllegalArgumentException("nozzleId must be positive");
        }
    }
}
