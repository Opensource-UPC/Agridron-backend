

package pe.com.agridron.inventory.domain.model.valueobjects;

/**
 * Reference to the nozzle installed in a drone.
 *
 * <p>The drone does not keep the whole nozzle (it is another aggregate), only its identifier.</p>
 *
 * @param id nozzle identifier, always positive
 */
public record NozzleId(Long id) {

    public NozzleId {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("nozzleId must be positive");
        }
    }
}