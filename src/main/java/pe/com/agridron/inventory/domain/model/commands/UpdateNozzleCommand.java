package pe.com.agridron.inventory.domain.model.commands;

/**
 * Command to update a nozzle and its warehouse stock (DR-004).
 *
 * @param nozzleId     nozzle to update
 * @param type         nozzle type
 * @param diameterMm   diameter in millimeters
 * @param goodUnits    units in good state
 * @param wornUnits    worn units
 * @param damagedUnits damaged units
 */
public record UpdateNozzleCommand(
        Long nozzleId,
        String type,
        Double diameterMm,
        int goodUnits,
        int wornUnits,
        int damagedUnits) {

    public UpdateNozzleCommand {
        if (nozzleId == null || nozzleId <= 0) {
            throw new IllegalArgumentException("nozzleId must be positive");
        }
    }
}
