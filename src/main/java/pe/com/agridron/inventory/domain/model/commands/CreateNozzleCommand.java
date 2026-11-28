
package pe.com.agridron.inventory.domain.model.commands;

/**
 * Command to register a new nozzle type in the catalog (DR-004).
 *
 * @param type         nozzle type (for example, flat-fan or hollow-cone)
 * @param diameterMm   diameter in millimeters
 * @param goodUnits    initial units in good state
 * @param wornUnits    initial worn units
 * @param damagedUnits initial damaged units
 */
public record CreateNozzleCommand(
        String type,
        Double diameterMm,
        int goodUnits,
        int wornUnits,
        int damagedUnits) {

    public CreateNozzleCommand {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("type is required");
        }
        if (diameterMm == null || diameterMm <= 0) {
            throw new IllegalArgumentException("diameterMm must be positive");
        }
        if (goodUnits < 0 || wornUnits < 0 || damagedUnits < 0) {
            throw new IllegalArgumentException("units must not be negative");
        }
    }
}