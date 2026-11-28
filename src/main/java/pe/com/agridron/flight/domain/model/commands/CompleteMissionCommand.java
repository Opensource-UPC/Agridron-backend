package pe.com.agridron.flight.domain.model.commands;

import java.math.BigDecimal;

/**
 * Completes an in-progress mission.
 *
 * @param missionId           the mission to complete
 * @param areaSprayedHectares the actual area sprayed in hectares (must be positive)
 */
public record CompleteMissionCommand(Long missionId, BigDecimal areaSprayedHectares) {
}
