package pe.com.agridron.inventory.domain.model.commands;

/**
 * Command to delete an agrochemical product.
 *
 * @param agrochemicalId product to delete
 */
public record DeleteAgrochemicalCommand(Long agrochemicalId) {

    public DeleteAgrochemicalCommand {
        if (agrochemicalId == null || agrochemicalId <= 0) {
            throw new IllegalArgumentException("agrochemicalId must be positive");
        }
    }
}
